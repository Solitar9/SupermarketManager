package com.src.Dto.Response.Order;

import com.src.Dto.Response.Payment.GetPaymentResponseDto;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDateTime;

// Chi tiết đơn hàng
public class GetOrderDetailResponseDto {
    private Long id;
    private String code;
    private String status;
    private String paymentMethod;
    private BigDecimal totalAmount;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime cancelledAt;
    private String cancelReason;
    private List<GetOrderItemResponseDto> items = new ArrayList<>();
    private List<GetPaymentResponseDto> payments = new ArrayList<>();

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

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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
