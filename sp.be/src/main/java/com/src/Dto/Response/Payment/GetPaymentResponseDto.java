package com.src.Dto.Response.Payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO đại diện cho một lần thanh toán thuộc đơn hàng (sales.payments)
public class GetPaymentResponseDto {
    private Long id; // ID bản ghi thanh toán
    private Long orderId; // ID đơn hàng liên kết (sales.orders)
    private String method; // Phương thức thanh toán (ví dụ: CASH, BANK_TRANSFER, QR...)
    private String status; // Trạng thái thanh toán (ví dụ: PENDING, PAID, FAILED, CANCELLED...)
    private BigDecimal amount; // Số tiền thanh toán
    private String providerOrderCode; // Mã đơn phía cổng thanh toán (unique)
    private String checkoutUrl; // Đường dẫn trang thanh toán cổng thanh toán
    private String qrCode; // Dữ liệu hoặc chuỗi mã QR thanh toán
    private LocalDateTime requestedAt; // Thời điểm khởi tạo yêu cầu thanh toán
    private LocalDateTime expiredAt; // Thời điểm hết hạn phiên thanh toán
    private LocalDateTime paidAt; // Thời điểm thanh toán thành công
    private LocalDateTime createdAt; // Thời điểm tạo bản ghi
    private LocalDateTime updatedAt; // Thời điểm cập nhật gần nhất

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getProviderOrderCode() {
        return providerOrderCode;
    }

    public void setProviderOrderCode(String providerOrderCode) {
        this.providerOrderCode = providerOrderCode;
    }

    public String getCheckoutUrl() {
        return checkoutUrl;
    }

    public void setCheckoutUrl(String checkoutUrl) {
        this.checkoutUrl = checkoutUrl;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}