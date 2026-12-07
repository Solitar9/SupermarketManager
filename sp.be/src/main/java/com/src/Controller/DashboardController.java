package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Interface.DashboardService;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import com.sun.net.httpserver.HttpExchange;
import java.net.URI;

// Điều phối các endpoint thống kê dữ liệu dashboard
public class DashboardController extends BaseController {

    // Khởi tạo controller với service dashboard và bộ lọc xác thực
    public DashboardController(DashboardService dashboardService, AuthFilter authFilter) {
        super("/dashboard", authFilter);

        // GET : thống kê doanh thu theo từng năm trong khoảng [from, to]
        get("/revenue/yearly", true, exchange -> {
            Integer from = parseOptionalIntQuery(exchange, "from");
            Integer to = parseOptionalIntQuery(exchange, "to");
            return dashboardService.getYearlyRevenue(from, to);
        });
    }

    // Đọc query param kiểu số nguyên nếu có; báo lỗi nếu truyền sai định dạng
    private Integer parseOptionalIntQuery(HttpExchange exchange, String key) {
        URI uri = exchange.getRequestURI();
        String rawQuery = uri.getRawQuery();
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }

        for (String pair : rawQuery.split("&")) {
            int eqIdx = pair.indexOf('=');
            String name = eqIdx >= 0 ? pair.substring(0, eqIdx) : pair;
            if (!name.equals(key)) {
                continue;
            }
            String value = eqIdx >= 0 ? pair.substring(eqIdx + 1) : "";
            if (value.isBlank()) {
                return null;
            }
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException ex) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Tham số '" + key + "' phải là số nguyên hợp lệ");
            }
        }
        return null;
    }
}