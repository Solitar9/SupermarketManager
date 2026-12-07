package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.DashboardRepository;
import com.src.Dto.Response.Dashboard.GetYearlyRevenueResponseDto;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.DashboardService;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Xử lý nghiệp vụ thống kê doanh thu theo năm cho dashboard
public class DashboardServiceImpl extends BaseService implements DashboardService {

    private final DashboardRepository dashboardRepository;

    // Khởi tạo service với DB context và repository dashboard
    public DashboardServiceImpl(SpDbContext db, DashboardRepository dashboardRepository) {
        super(db);
        this.dashboardRepository = dashboardRepository;
    }

    // Lấy doanh thu từng năm trong khoảng [from, to] và kiểm tra from <= to
    @Override
    public List<GetYearlyRevenueResponseDto> getYearlyRevenue(Integer from, Integer to) {
        logger.info("getYearlyRevenue, from=" + from + ", to=" + to);

        int currentYear = LocalDate.now().getYear();
        int fromYear = (from != null) ? from : currentYear;
        int toYear = (to != null) ? to : currentYear;

        // Kiểm tra điều kiện khoảng năm hợp lệ: from <= to
        if (fromYear > toYear) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Năm bắt đầu (from) phải nhỏ hơn hoặc bằng năm kết thúc (to)");
        }

        return db.inTransaction(() -> {
            List<Object[]> rawRows = dashboardRepository.findYearlyRevenueRaw(fromYear, toYear);

            // Gom dữ liệu truy vấn theo năm để bù đủ các năm không có đơn trong khoảng [fromYear, toYear]
            Map<Integer, GetYearlyRevenueResponseDto> byYear = new HashMap<>();
            for (Object[] row : rawRows) {
                if (row == null || row.length < 3 || row[0] == null) {
                    continue;
                }
                int year = ((Number) row[0]).intValue();
                BigDecimal revenue = DashboardRepository.toBigDecimal(row[1]);
                long orderCount = row[2] != null ? ((Number) row[2]).longValue() : 0L;

                GetYearlyRevenueResponseDto item = new GetYearlyRevenueResponseDto();
                item.setYear(year);
                item.setRevenue(revenue);
                item.setOrderCount(orderCount);
                byYear.put(year, item);
            }

            List<GetYearlyRevenueResponseDto> result = new ArrayList<>();
            for (int y = fromYear; y <= toYear; y++) {
                GetYearlyRevenueResponseDto item = byYear.get(y);
                if (item == null) {
                    item = new GetYearlyRevenueResponseDto();
                    item.setYear(y);
                    item.setRevenue(BigDecimal.ZERO);
                    item.setOrderCount(0L);
                }
                result.add(item);
            }

            return result;
        });
    }
}