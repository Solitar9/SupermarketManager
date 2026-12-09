package com.src.Dto.Response.Dashboard;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Lô sắp hết hạn, đã quá hạn hoặc tồn lâu, kèm mức giảm gợi ý
public class StockLotAlertResponseDto {
    private Long productId;
    private String productCode;
    private String productName;
    private String unit;
    private int remainingQuantity;
    private LocalDate expiryDate;
    private boolean expired;
    private LocalDateTime receivedAt;
    private int discountPercent;
    private int suggestedDiscount;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getRemainingQuantity() {
        return remainingQuantity;
    }

    public void setRemainingQuantity(int remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean getExpired() {
        return expired;
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(LocalDateTime receivedAt) {
        this.receivedAt = receivedAt;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public int getSuggestedDiscount() {
        return suggestedDiscount;
    }

    public void setSuggestedDiscount(int suggestedDiscount) {
        this.suggestedDiscount = suggestedDiscount;
    }
}
