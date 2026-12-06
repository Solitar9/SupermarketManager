package com.src.Dto.Response.Import;

import com.src.Entity.ImportReceipt;
import com.src.Entity.Product;

import java.math.BigDecimal;

public class CreateImportReceiptItemResponseDto {
    private Long receiptId;
    private Long productId;
    private int quantity;
    private BigDecimal importPrice;

    public Long getReceiptId() {
        return receiptId;
    }
    public void setReceiptId(Long receiptId) {
        this.receiptId = receiptId;
    }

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
}
