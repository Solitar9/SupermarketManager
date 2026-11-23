package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "stock_adjustments", schema = DbSchemas.INVENTORY)
@Check(constraints = "quantity_before >= 0")
@Check(constraints = "quantity_after >= 0")
@Check(constraints = "quantity_before <> quantity_after")

public class Stock_adjustments extends BaseEntity {

    @Column(nullable = false)
    private long product_id;

    @PositiveOrZero
    @Column(nullable = false)
    private int quantity_before;

    @PositiveOrZero
    @Column(nullable = false)
    private int quantity_after;

    @Column(nullable = false, length = 400)
    private String reason;

    public long getProduct_id() {
        return product_id;
    }

    public void setProduct_id(long product_id) {
        this.product_id = product_id;
    }

    public int getQuantity_before() {
        return quantity_before;
    }

    public void setQuantity_before(int quantity_before) {
        this.quantity_before = quantity_before;
    }

    public int getQuantity_after() {
        return quantity_after;
    }

    public void setQuantity_after(int quantity_after) {
        this.quantity_after = quantity_after;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
