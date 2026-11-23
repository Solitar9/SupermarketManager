package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "stock_adjustments", schema = DbSchemas.INVENTORY)
@Check(constraints = "quantityBefore >= 0")//Số lượng trước và sau của mặt hàng là lớn hơn hoặc bằng 0
@Check(constraints = "quantityAfter >= 0")
@Check(constraints = "quantityBefore <> quantityAfter")//Số lượng trước khác số lượng sau

//Bảng quản lý thay đổi kho hàng
public class StockAdjustment extends BaseEntity {

    //Sản phẩm được thay đổi tồn kho
    //Khóa phụ
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productId",nullable = false)
    private Product product;

    //Số lượng trước
    @PositiveOrZero
    @Column(nullable = false)
    private int quantityBefore;

    //Số lượng sau
    @PositiveOrZero
    @Column(nullable = false)
    private int quantityAfter;

    //Lý do gây ra sự thay đổi số lượng tồn kho
    @Column(nullable = false, length = 255)
    private String reason;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantityBefore() {
        return quantityBefore;
    }

    public void setQuantityBefore(int quantityBefore) {
        this.quantityBefore = quantityBefore;
    }

    public int getQuantityAfter() {
        return quantityAfter;
    }

    public void setQuantityAfter(int quantityAfter) {
        this.quantityAfter = quantityAfter;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
