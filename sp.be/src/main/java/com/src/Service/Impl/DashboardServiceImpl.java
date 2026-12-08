package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.DashboardRepository;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.DbContext.Repository.Impl.StockLotRepository;
import com.src.Dto.Request.Dashboard.GetMonthlyRevenueRequestDto;
import com.src.Dto.Request.Dashboard.GetProductMovementRequestDto;
import com.src.Dto.Request.Dashboard.GetYearlyRevenueRequestDto;
import com.src.Dto.Response.Dashboard.GetProductMovementResponseDto;
import com.src.Dto.Response.Dashboard.GetRevenueResponseDto;
import com.src.Dto.Response.Dashboard.GetStockAlertResponseDto;
import com.src.Dto.Response.Dashboard.LowStockResponseDto;
import com.src.Dto.Response.Dashboard.StockLotAlertResponseDto;
import com.src.Entity.Product;
import com.src.Entity.StockLot;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.DashboardService;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.HttpRequest.BaseRequest.DateRange;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardServiceImpl extends BaseService implements DashboardService {
    private final DashboardRepository dashboardRepository;
    private final ProductRepository productRepository;
    private final StockLotRepository stockLotRepository;

    public DashboardServiceImpl(SpDbContext db, DashboardRepository dashboardRepository, ProductRepository productRepository, StockLotRepository stockLotRepository) {
        super(db);
        this.dashboardRepository = dashboardRepository;
        this.productRepository = productRepository;
        this.stockLotRepository = stockLotRepository;
    }

    // Đủ 12 tháng, tháng không có đơn trả 0
    @Override
    public List<GetRevenueResponseDto> getMonthlyRevenue(GetMonthlyRevenueRequestDto dto) {
        int year = dto.getYear() == null ? LocalDate.now().getYear() : dto.getYear();
        if (year < 2000 || year > 2100) {
            throw new UserFriendlyException(ErrorCodes.DASHBOARD_YEAR_INVALID);
        }
        return buildRevenue("month", 1, 12, LocalDateTime.of(year, 1, 1, 0, 0), LocalDateTime.of(year + 1, 1, 1, 0, 0));
    }

    // Mặc định 5 năm gần nhất
    @Override
    public List<GetRevenueResponseDto> getYearlyRevenue(GetYearlyRevenueRequestDto dto) {
        int to = dto.getTo() == null ? LocalDate.now().getYear() : dto.getTo();
        int from = dto.getFrom() == null ? to - 4 : dto.getFrom();
        if (from < 2000 || to > 2100 || from > to || to - from >= AppConstants.MAX_REVENUE_YEARS) {
            throw new UserFriendlyException(ErrorCodes.DASHBOARD_YEAR_INVALID);
        }
        return buildRevenue("year", from, to, LocalDateTime.of(from, 1, 1, 0, 0), LocalDateTime.of(to + 1, 1, 1, 0, 0));
    }

    // Ghép doanh thu với giá vốn cho từng kỳ từ first tới last
    protected List<GetRevenueResponseDto> buildRevenue(String part, int first, int last, LocalDateTime start, LocalDateTime end) {
        return db.inTransaction(() -> {
            Map<Integer, Object[]> rows = new HashMap<>();
            dashboardRepository.findRevenue(part, start, end).forEach(row -> rows.put(((Number) row[0]).intValue(), row));
            Map<Integer, BigDecimal> costs = dashboardRepository.findCost(part, start, end);

            List<GetRevenueResponseDto> result = new ArrayList<>();
            for (int period = first; period <= last; period++) {
                Object[] row = rows.get(period);
                BigDecimal revenue = row == null ? BigDecimal.ZERO : (BigDecimal) row[1];
                GetRevenueResponseDto item = new GetRevenueResponseDto();
                item.setPeriod(period);
                item.setRevenue(revenue);
                item.setProfit(revenue.subtract(costs.getOrDefault(period, BigDecimal.ZERO)));
                item.setOrderCount(row == null ? 0 : (Long) row[2]);
                result.add(item);
            }
            return result;
        });
    }

    // Mọi mặt hàng, kể cả không phát sinh trong kỳ
    @Override
    public List<GetProductMovementResponseDto> getProductMovement(GetProductMovementRequestDto dto) {
        DateRange range = DateRange.parse(dto.getFrom(), dto.getTo());
        return db.inTransaction(() -> {
            Map<Long, Long> imported = dashboardRepository.sumImported(range);
            Map<Long, Long> sold = dashboardRepository.sumSold(range);
            Map<Long, Long> adjusted = dashboardRepository.sumAdjusted(range);
            return productRepository.findAllOrderByCode().stream().map(product -> {
                GetProductMovementResponseDto item = new GetProductMovementResponseDto();
                item.setProductId(product.getId());
                item.setProductCode(product.getCode());
                item.setProductName(product.getName());
                item.setUnit(product.getUnit());
                item.setImported(imported.getOrDefault(product.getId(), 0L));
                item.setSold(sold.getOrDefault(product.getId(), 0L));
                item.setAdjusted(adjusted.getOrDefault(product.getId(), 0L));
                item.setStockQuantity(product.getStockQuantity());
                return item;
            }).toList();
        });
    }

    // Sắp hết: tồn dưới ngưỡng. Sắp hết hạn: gồm cả lô đã quá hạn. Tồn lâu: nhập quá số ngày quy định
    @Override
    public GetStockAlertResponseDto getStockAlerts() {
        LocalDate today = LocalDate.now();
        return db.inTransaction(() -> {
            GetStockAlertResponseDto result = new GetStockAlertResponseDto();
            result.setLowStock(productRepository.findLowStock(AppConstants.LOW_STOCK_THRESHOLD).stream().map(product -> {
                LowStockResponseDto item = new LowStockResponseDto();
                item.setProductId(product.getId());
                item.setProductCode(product.getCode());
                item.setProductName(product.getName());
                item.setUnit(product.getUnit());
                item.setStockQuantity(product.getStockQuantity());
                return item;
            }).toList());
            result.setExpiring(stockLotRepository.findExpiringBefore(today.plusDays(AppConstants.NEAR_EXPIRY_DAYS)).stream()
                    .map(lot -> toAlert(lot, AppConstants.SUGGESTED_DISCOUNT_NEAR_EXPIRY))
                    .toList());
            result.setOldStock(stockLotRepository.findReceivedBefore(today.minusDays(AppConstants.OLD_STOCK_DAYS).atStartOfDay()).stream()
                    .map(lot -> toAlert(lot, AppConstants.SUGGESTED_DISCOUNT_OLD_STOCK))
                    .toList());
            return result;
        });
    }

    // Đổi lô sang dòng cảnh báo. Gọi bên trong transaction
    protected StockLotAlertResponseDto toAlert(StockLot lot, int suggestedDiscount) {
        Product product = lot.getProduct();
        StockLotAlertResponseDto item = new StockLotAlertResponseDto();
        item.setProductId(product.getId());
        item.setProductCode(product.getCode());
        item.setProductName(product.getName());
        item.setUnit(product.getUnit());
        item.setRemainingQuantity(lot.getRemainingQuantity());
        item.setExpiryDate(lot.getExpiryDate());
        item.setExpired(lot.getExpiryDate() != null && lot.getExpiryDate().isBefore(LocalDate.now()));
        item.setReceivedAt(lot.getCreatedAt());
        item.setDiscountPercent(product.getDiscountPercent());
        item.setSuggestedDiscount(suggestedDiscount);
        return item;
    }
}
