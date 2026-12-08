package com.src.Entity;

import java.time.LocalDate;
import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;


@Entity
@Table(name = "import_receipt_items", schema = DbSchemas.INVENTORY)
@Check(constraints = "quantity > 0")
@Check(constraints = "importPrice >= 0")

//Class quản lý mặt hàng nhập về
public class ImportReceiptItem extends BaseEntity {

    //Hóa đơn có sự nhập mặt hàng này(mặt hàng này được nhập thuộc hóa đơn nào)
    //Có cascade(tức nếu xóa hóa đơn thì mặt hàng thuộc lần nhập này không có ý nghĩa
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receiptId", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ImportReceipt receipt;


    // Mặt hàng được nhập
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productId", nullable = false)
    private Product product;

    //Số lượng nhập
    @Positive
    @Column(nullable = false)
    private int quantity;

    //Giá nhập
    @PositiveOrZero
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal importPrice;

    //Getter và setter
    public ImportReceipt getReceipt() {
        return receipt;
    }

    public void setReceipt(ImportReceipt receipt) {
        this.receipt = receipt;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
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

    //Hạn sử dụng của lô nhập, null là hàng không có hạn
    private LocalDate expiryDate;

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
}
