package com.src.Service.Interface;

import com.src.Shared.HttpRequest.File.FileResponse;
import com.src.Dto.Response.Payment.GetPaymentStatusResponseDto;
import com.src.Dto.Request.Order.CancelOrderRequestDto;
import com.src.Dto.Request.Order.CreateOrderRequestDto;
import com.src.Dto.Request.Order.GetPagingOrderRequestDto;
import com.src.Dto.Request.Order.PayOrderRequestDto;
import com.src.Dto.Response.Order.GetOrderDetailResponseDto;
import com.src.Dto.Response.Order.GetOrderResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;

public interface OrderService {
    // Danh sách đơn có lọc và phân trang
    BaseResponsePagingDto<GetOrderResponseDto> findPaging(GetPagingOrderRequestDto dto);

    // Chi tiết đơn kèm dòng hàng và lịch sử thanh toán
    GetOrderDetailResponseDto findById(Long id);

    // Tạo đơn chờ thanh toán, chưa trừ kho
    GetOrderDetailResponseDto create(Long userId, CreateOrderRequestDto dto);

    // Huỷ đơn đang chờ thanh toán
    GetOrderDetailResponseDto cancel(Long id, CancelOrderRequestDto dto);

    // CASH: thu tiền, trừ kho ngay. SEPAY: tạo QR chờ khách chuyển khoản
    GetOrderDetailResponseDto pay(Long userId, Long id, PayOrderRequestDto dto);

    // Hỏi cổng xem tiền đã về chưa, đủ thì hoàn tất đơn
    GetPaymentStatusResponseDto checkPayment(Long id);

    // File PDF hoá đơn của đơn đã thanh toán
    FileResponse exportInvoice(Long id);

    // Xử lý các lần chuyển khoản quá hạn (job chạy nền)
    void expirePayments();
}
