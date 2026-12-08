package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Dashboard.GetMonthlyRevenueRequestDto;
import com.src.Dto.Request.Dashboard.GetProductMovementRequestDto;
import com.src.Dto.Request.Dashboard.GetYearlyRevenueRequestDto;
import com.src.Service.Interface.DashboardService;

// Các API thống kê, đường dẫn gốc /api/dashboard
public class DashboardController extends BaseController {
    public DashboardController(DashboardService dashboardService, AuthFilter authFilter) {
        super("/dashboard", authFilter);

        // GET /api/dashboard/revenue/monthly?year=: doanh thu và lãi gộp 12 tháng
        get("/revenue/monthly", true, GetMonthlyRevenueRequestDto.class,
                exchange -> dashboardService.getMonthlyRevenue(readQuery(exchange, GetMonthlyRevenueRequestDto.class)));

        // GET /api/dashboard/revenue/yearly?from=&to=: doanh thu và lãi gộp theo năm
        get("/revenue/yearly", true, GetYearlyRevenueRequestDto.class,
                exchange -> dashboardService.getYearlyRevenue(readQuery(exchange, GetYearlyRevenueRequestDto.class)));

        // GET /api/dashboard/product-movement?from=&to=: nhập, bán, điều chỉnh, tồn từng mặt hàng
        get("/product-movement", true, GetProductMovementRequestDto.class,
                exchange -> dashboardService.getProductMovement(readQuery(exchange, GetProductMovementRequestDto.class)));

        // GET /api/dashboard/stock-alerts: hàng sắp hết, sắp hết hạn, tồn lâu
        get("/stock-alerts", true, exchange -> dashboardService.getStockAlerts());
    }
}
