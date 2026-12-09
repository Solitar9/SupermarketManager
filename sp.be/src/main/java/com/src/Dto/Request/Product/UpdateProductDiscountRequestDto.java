package com.src.Dto.Request.Product;

// Phần trăm giảm giá, 0 là bỏ giảm
public class UpdateProductDiscountRequestDto {
    private Integer discountPercent;

    public Integer getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(Integer discountPercent) {
        this.discountPercent = discountPercent;
    }
}
