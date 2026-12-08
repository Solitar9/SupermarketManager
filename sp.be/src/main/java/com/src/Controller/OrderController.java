package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Order.CancelOrderRequestDto;
import com.src.Dto.Request.Order.CreateOrderRequestDto;
import com.src.Dto.Request.Order.GetPagingOrderRequestDto;
import com.src.Dto.Request.Order.PayOrderRequestDto;
import com.src.Service.Interface.OrderService;

// Các API đơn hàng, đường dẫn gốc /api/orders
public class OrderController extends BaseController {
    public OrderController(OrderService orderService, AuthFilter authFilter) {
        super("/orders", authFilter);

        // GET /api/orders: danh sách đơn, tìm theo mã, lọc trạng thái và khoảng ngày
        get("", true, GetPagingOrderRequestDto.class,
                exchange -> orderService.findPaging(readQuery(exchange, GetPagingOrderRequestDto.class)));

        // GET /api/orders/{id}: chi tiết đơn kèm dòng hàng và lịch sử thanh toán
        get("/{id}", true, exchange -> orderService.findById(pathParamLong(exchange, "id")));

        // POST /api/orders: tạo đơn chờ thanh toán
        post("", true, CreateOrderRequestDto.class,
                exchange -> orderService.create(currentUserId(exchange), readBody(exchange, CreateOrderRequestDto.class)));

        // POST /api/orders/{id}/cancel: huỷ đơn chờ thanh toán
        post("/{id}/cancel", true, CancelOrderRequestDto.class,
                exchange -> orderService.cancel(pathParamLong(exchange, "id"), readBody(exchange, CancelOrderRequestDto.class)));

        // GET /api/orders/{id}/invoice: tải hoá đơn PDF của đơn đã thanh toán
        get("/{id}/invoice", true, exchange -> orderService.exportInvoice(pathParamLong(exchange, "id")));

        // GET /api/orders/{id}/payment-status: hỏi tiền chuyển khoản đã về chưa
        get("/{id}/payment-status", true, exchange -> orderService.checkPayment(pathParamLong(exchange, "id")));

        // POST /api/orders/{id}/pay: thu tiền mặt hoặc tạo QR chuyển khoản
        post("/{id}/pay", true, PayOrderRequestDto.class,
                exchange -> orderService.pay(currentUserId(exchange), pathParamLong(exchange, "id"), readBody(exchange, PayOrderRequestDto.class)));
    }
}
