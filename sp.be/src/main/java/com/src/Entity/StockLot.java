package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.LocalDate;

// Một lô hàng trong kho (hạn dùng, giá vốn, số còn lại). createdAt là ngày nhập lô. Bảng inventory.stock_lots
@Entity
@Table(name = "stock_lots", schema = DbSchemas.INVENTORY)
@Check(constraints = "remainingQuantity >= 0")
public class StockLot extends BaseEntity {

    // Mặt hàng của lô
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productId", nullable = false)
    private Product product;

    // Dòng phiếu nhập tạo ra lô, null khi lô sinh ra do kiểm kê thấy dư
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiptItemId")
    private ImportReceiptItem receiptItem;

    // Hạn sử dụng, null là hàng không có hạn
    private LocalDate expiryDate;

    // Giá vốn của 1 đơn vị
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal importPrice;

    // Số còn lại của lô
    @Column(nullable = false)
    private int remainingQuantity;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ImportReceiptItem getReceiptItem() {
        return receiptItem;
    }

    public void setReceiptItem(ImportReceiptItem receiptItem) {
        this.receiptItem = receiptItem;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BigDecimal getImportPrice() {
        return importPrice;
    }

    public void setImportPrice(BigDecimal importPrice) {
        this.importPrice = importPrice;
    }

    public int getRemainingQuantity() {
        return remainingQuantity;
    }

    public void setRemainingQuantity(int remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }
}
