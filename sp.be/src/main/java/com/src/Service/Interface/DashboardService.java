package com.src.Service.Interface;

import com.src.Dto.Response.Dashboard.GetYearlyRevenueResponseDto;
import java.util.List;

// Interface nghiệp vụ thống kê dữ liệu dashboard
public interface DashboardService {
    List<GetYearlyRevenueResponseDto> getYearlyRevenue(Integer from, Integer to);
}