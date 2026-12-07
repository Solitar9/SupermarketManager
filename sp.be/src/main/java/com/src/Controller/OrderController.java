package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Service.Interface.OrderService;

// Điều phối endpoint chi tiết đơn hàng
public class OrderController extends BaseController {

    // Khởi tạo controller với service đơn hàng và bộ lọc xác thực
    public OrderController(OrderService orderService, AuthFilter authFilter) {
        super("/orders", authFilter);

        // GET : xem chi tiết 1 đơn hàng kèm các dòng hàng và lịch sử thanh toán
        get("/{id}", true, exchange -> orderService.findById(pathParamLong(exchange, "id")));
    }
}