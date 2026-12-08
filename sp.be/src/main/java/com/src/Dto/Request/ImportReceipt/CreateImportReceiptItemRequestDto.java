package com.src.Dto.Request.ImportReceipt;

import java.math.BigDecimal;

// Một dòng phiếu nhập, expiryDate dạng yyyy-MM-dd (bỏ trống nếu hàng không có hạn)
public class CreateImportReceiptItemRequestDto {
    private Long productId;
    private int quantity;
    private BigDecimal importPrice;
    private String expiryDate;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getImportPrice() {
        return importPrice;
    }

    public void setImportPrice(BigDecimal importPrice) {
        this.importPrice = importPrice;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }
}
