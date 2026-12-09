package com.src.Service.Interface;

import com.src.Dto.Request.Dashboard.GetMonthlyRevenueRequestDto;
import com.src.Dto.Request.Dashboard.GetProductMovementRequestDto;
import com.src.Dto.Request.Dashboard.GetYearlyRevenueRequestDto;
import com.src.Dto.Response.Dashboard.GetProductMovementResponseDto;
import com.src.Dto.Response.Dashboard.GetRevenueResponseDto;
import com.src.Dto.Response.Dashboard.GetStockAlertResponseDto;
import java.util.List;

public interface DashboardService {
    // Doanh thu, lãi gộp 12 tháng của một năm
    List<GetRevenueResponseDto> getMonthlyRevenue(GetMonthlyRevenueRequestDto dto);

    // Doanh thu, lãi gộp theo từng năm
    List<GetRevenueResponseDto> getYearlyRevenue(GetYearlyRevenueRequestDto dto);

    // Nhập - bán - điều chỉnh - tồn của từng mặt hàng
    List<GetProductMovementResponseDto> getProductMovement(GetProductMovementRequestDto dto);

    // Hàng sắp hết, sắp hết hạn, tồn lâu
    GetStockAlertResponseDto getStockAlerts();
}
