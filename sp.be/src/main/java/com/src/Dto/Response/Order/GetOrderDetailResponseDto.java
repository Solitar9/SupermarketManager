package com.src.Dto.Response.Order;

import com.src.Dto.Response.Payment.GetPaymentResponseDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// DTO trả về thông tin chi tiết đơn hàng kèm danh sách dòng hàng và lịch sử thanh toán
public class GetOrderDetailResponseDto {
    private Long id; // ID đơn hàng
    private String code; // Mã đơn hàng (unique)
    private String status; // Trạng thái đơn hàng
    private String paymentMethod; // Phương thức thanh toán
    private BigDecimal totalAmount; // Tổng giá trị đơn hàng
    private Long createdBy; // ID người tạo đơn (auth.users)
    private LocalDateTime paidAt; // Thời điểm thanh toán hoàn tất
    private LocalDateTime cancelledAt; // Thời điểm hủy đơn
    private String cancelReason; // Lý do hủy đơn
    private LocalDateTime createdAt; // Thời điểm tạo đơn
    private LocalDateTime updatedAt; // Thời điểm cập nhật gần nhất
    private List<GetOrderItemResponseDto> items = new ArrayList<>(); // Danh sách các dòng hàng trong đơn
    private List<GetPaymentResponseDto> payments = new ArrayList<>(); // Lịch sử các lần thanh toán của đơn

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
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

    public List<GetOrderItemResponseDto> getItems() {
        return items;
    }

    public void setItems(List<GetOrderItemResponseDto> items) {
        this.items = items;
    }

    public List<GetPaymentResponseDto> getPayments() {
        return payments;
    }

    public void setPayments(List<GetPaymentResponseDto> payments) {
        this.payments = payments;
    }
}