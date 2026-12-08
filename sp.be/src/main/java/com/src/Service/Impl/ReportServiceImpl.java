package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.DashboardRepository;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.DbContext.Repository.Impl.ReportRepository;
import com.src.Dto.Request.Report.GetReportRequestDto;
import com.src.Dto.Response.Report.GetReportResponseDto;
import com.src.Dto.Response.Report.ReportCategoryDto;
import com.src.Dto.Response.Report.ReportDayDto;
import com.src.Dto.Response.Report.ReportImportDto;
import com.src.Dto.Response.Report.ReportOrderDto;
import com.src.Dto.Response.Report.ReportProductDto;
import com.src.Dto.Response.Report.ReportStockDto;
import com.src.Dto.Response.Report.ReportSummaryDto;
import com.src.Entity.ImportReceiptItem;
import com.src.Entity.Order;
import com.src.Entity.OrderItem;
import com.src.Entity.Product;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ReportService;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.Constant.PaymentMethod;
import com.src.Shared.HttpRequest.BaseRequest.DateRange;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.src.Shared.HttpRequest.File.FileResponse;
import com.src.Util.ReportExcel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportServiceImpl extends BaseService implements ReportService {
    private final ReportRepository reportRepository;
    private final DashboardRepository dashboardRepository;
    private final ProductRepository productRepository;

    public ReportServiceImpl(SpDbContext db, ReportRepository reportRepository, DashboardRepository dashboardRepository, ProductRepository productRepository) {
        super(db);
        this.reportRepository = reportRepository;
        this.dashboardRepository = dashboardRepository;
        this.productRepository = productRepository;
    }

    // Cộng dồn từng dòng bán vào ngày, mặt hàng, danh mục, đơn nên các bảng luôn khớp số tổng
    @Override
    public GetReportResponseDto getReport(GetReportRequestDto dto) {
        DateRange range = DateRange.parse(dto.getFrom(), dto.getTo());
        LocalDate to = range.to() == null ? LocalDate.now() : range.to().toLocalDate().minusDays(1);
        LocalDate from = range.from() == null ? to.withDayOfMonth(1) : range.from().toLocalDate();
        if (from.isAfter(to)) {
            throw new UserFriendlyException(ErrorCodes.DATE_RANGE_INVALID);
        }
        if (ChronoUnit.DAYS.between(from, to) >= AppConstants.MAX_REPORT_DAYS) {
            throw new UserFriendlyException(ErrorCodes.REPORT_RANGE_TOO_LONG);
        }
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        return db.inTransaction(() -> {
            ReportSummaryDto summary = new ReportSummaryDto();
            summary.setRevenue(BigDecimal.ZERO);
            summary.setCost(BigDecimal.ZERO);
            summary.setProfit(BigDecimal.ZERO);
            summary.setCashRevenue(BigDecimal.ZERO);
            summary.setTransferRevenue(BigDecimal.ZERO);
            summary.setImportAmount(BigDecimal.ZERO);
            summary.setStockValue(BigDecimal.ZERO);

            // Đủ mọi ngày trong kỳ, ngày không bán để 0 để biểu đồ không bị đứt
            Map<LocalDate, ReportDayDto> days = new LinkedHashMap<>();
            for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
                ReportDayDto day = new ReportDayDto();
                day.setDate(date);
                day.setRevenue(BigDecimal.ZERO);
                day.setCost(BigDecimal.ZERO);
                day.setProfit(BigDecimal.ZERO);
                day.setCashRevenue(BigDecimal.ZERO);
                day.setTransferRevenue(BigDecimal.ZERO);
                days.put(date, day);
            }
            Map<Long, ReportProductDto> products = new LinkedHashMap<>();
            Map<Long, ReportCategoryDto> categories = new LinkedHashMap<>();
            Map<Long, ReportOrderDto> orders = new LinkedHashMap<>();

            for (OrderItem item : reportRepository.findPaidItems(start, end)) {
                Order order = item.getOrder();
                Product product = item.getProduct();
                BigDecimal revenue = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                BigDecimal cost = item.getCostAmount();
                BigDecimal profit = revenue.subtract(cost);
                boolean cash = order.getPaymentMethod() == PaymentMethod.CASH;
                ReportDayDto day = days.get(order.getPaidAt().toLocalDate());

                ReportOrderDto orderRow = orders.get(order.getId());
                if (orderRow == null) {
                    orderRow = new ReportOrderDto();
                    orderRow.setCode(order.getCode());
                    orderRow.setPaidAt(order.getPaidAt());
                    orderRow.setPaymentMethod(order.getPaymentMethod().name());
                    orderRow.setRevenue(BigDecimal.ZERO);
                    orderRow.setProfit(BigDecimal.ZERO);
                    orders.put(order.getId(), orderRow);
                    day.setOrderCount(day.getOrderCount() + 1);
                }
                orderRow.setQuantity(orderRow.getQuantity() + item.getQuantity());
                orderRow.setRevenue(orderRow.getRevenue().add(revenue));
                orderRow.setProfit(orderRow.getProfit().add(profit));

                day.setRevenue(day.getRevenue().add(revenue));
                day.setCost(day.getCost().add(cost));
                day.setProfit(day.getProfit().add(profit));
                if (cash) {
                    day.setCashRevenue(day.getCashRevenue().add(revenue));
                    summary.setCashRevenue(summary.getCashRevenue().add(revenue));
                } else {
                    day.setTransferRevenue(day.getTransferRevenue().add(revenue));
                    summary.setTransferRevenue(summary.getTransferRevenue().add(revenue));
                }

                ReportProductDto productRow = products.computeIfAbsent(product.getId(), id -> {
                    ReportProductDto row = new ReportProductDto();
                    row.setProductCode(product.getCode());
                    row.setProductName(product.getName());
                    row.setCategoryName(product.getCategory().getName());
                    row.setUnit(product.getUnit());
                    row.setRevenue(BigDecimal.ZERO);
                    row.setCost(BigDecimal.ZERO);
                    row.setProfit(BigDecimal.ZERO);
                    return row;
                });
                productRow.setQuantity(productRow.getQuantity() + item.getQuantity());
                productRow.setRevenue(productRow.getRevenue().add(revenue));
                productRow.setCost(productRow.getCost().add(cost));
                productRow.setProfit(productRow.getProfit().add(profit));

                ReportCategoryDto categoryRow = categories.computeIfAbsent(product.getCategory().getId(), id -> {
                    ReportCategoryDto row = new ReportCategoryDto();
                    row.setCategoryName(product.getCategory().getName());
                    row.setRevenue(BigDecimal.ZERO);
                    row.setCost(BigDecimal.ZERO);
                    row.setProfit(BigDecimal.ZERO);
                    return row;
                });
                categoryRow.setQuantity(categoryRow.getQuantity() + item.getQuantity());
                categoryRow.setRevenue(categoryRow.getRevenue().add(revenue));
                categoryRow.setCost(categoryRow.getCost().add(cost));
                categoryRow.setProfit(categoryRow.getProfit().add(profit));

                summary.setRevenue(summary.getRevenue().add(revenue));
                summary.setCost(summary.getCost().add(cost));
                summary.setProfit(summary.getProfit().add(profit));
            }
            summary.setOrderCount(orders.size());

            List<ReportImportDto> imports = new ArrayList<>();
            for (ImportReceiptItem item : reportRepository.findImportItems(start, end)) {
                ReportImportDto row = new ReportImportDto();
                row.setReceiptCode(item.getReceipt().getCode());
                row.setImportedAt(item.getReceipt().getCreatedAt());
                row.setSupplierName(item.getReceipt().getSupplierName());
                row.setProductCode(item.getProduct().getCode());
                row.setProductName(item.getProduct().getName());
                row.setUnit(item.getProduct().getUnit());
                row.setQuantity(item.getQuantity());
                row.setImportPrice(item.getImportPrice());
                row.setAmount(item.getImportPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                row.setExpiryDate(item.getExpiryDate());
                imports.add(row);
                summary.setImportAmount(summary.getImportAmount().add(row.getAmount()));
            }

            DateRange period = new DateRange(start, end);
            Map<Long, Long> imported = dashboardRepository.sumImported(period);
            Map<Long, Long> sold = dashboardRepository.sumSold(period);
            Map<Long, Long> adjusted = dashboardRepository.sumAdjusted(period);
            Map<Long, BigDecimal> stockValues = reportRepository.sumStockValue();
            List<ReportStockDto> stocks = productRepository.findAllOrderByCode().stream().map(product -> {
                ReportStockDto row = new ReportStockDto();
                row.setProductCode(product.getCode());
                row.setProductName(product.getName());
                row.setCategoryName(product.getCategory().getName());
                row.setUnit(product.getUnit());
                row.setImported(imported.getOrDefault(product.getId(), 0L));
                row.setSold(sold.getOrDefault(product.getId(), 0L));
                row.setAdjusted(adjusted.getOrDefault(product.getId(), 0L));
                row.setStockQuantity(product.getStockQuantity());
                row.setStockValue(stockValues.getOrDefault(product.getId(), BigDecimal.ZERO));
                return row;
            }).toList();
            stocks.forEach(row -> summary.setStockValue(summary.getStockValue().add(row.getStockValue())));

            GetReportResponseDto result = new GetReportResponseDto();
            result.setFrom(from);
            result.setTo(to);
            result.setSummary(summary);
            result.setDays(new ArrayList<>(days.values()));
            result.setProducts(products.values().stream().sorted(Comparator.comparing(ReportProductDto::getRevenue).reversed()).toList());
            result.setCategories(categories.values().stream().sorted(Comparator.comparing(ReportCategoryDto::getRevenue).reversed()).toList());
            result.setOrders(new ArrayList<>(orders.values()));
            result.setImports(imports);
            result.setStocks(stocks);
            return result;
        });
    }

    @Override
    public FileResponse exportExcel(GetReportRequestDto dto) {
        GetReportResponseDto report = getReport(dto);
        return new FileResponse(ReportExcel.create(report), "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "bao-cao_" + report.getFrom() + "_" + report.getTo() + ".xlsx");
    }
}
