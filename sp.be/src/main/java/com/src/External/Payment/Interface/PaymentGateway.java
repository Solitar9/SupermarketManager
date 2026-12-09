package com.src.External.Payment.Interface;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Cổng nhận chuyển khoản. Service chỉ biết interface này, đổi cổng thì viết thêm 1 lớp
public interface PaymentGateway {
    // Đã đủ cấu hình để dùng chưa
    boolean isConfigured();

    // Link ảnh QR chuyển khoản đúng số tiền và nội dung
    String createQrUrl(String transferCode, BigDecimal amount);

    // Tổng tiền đã vào tài khoản nhận có nội dung chứa mã, trong khoảng thời gian cho trước
    BigDecimal findReceivedAmount(String transferCode, LocalDateTime from, LocalDateTime to);
}
