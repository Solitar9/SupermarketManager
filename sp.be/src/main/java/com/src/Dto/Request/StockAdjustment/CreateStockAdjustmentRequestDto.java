package com.src.Dto.Request.StockAdjustment;

// Kết quả kiểm kê một mặt hàng
public class CreateStockAdjustmentRequestDto {
    private Long productId;
    private Integer quantityAfter;
    private String reason;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantityAfter() {
        return quantityAfter;
    }

    public void setQuantityAfter(Integer quantityAfter) {
        this.quantityAfter = quantityAfter;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
