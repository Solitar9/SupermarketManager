package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name ="products",schema = DbSchemas.CATALOG)
public class Products extends BaseEntity {

    @Column(name ="code", nullable = false, unique = true)
    private String code;

    @Column(name ="name", length = 200)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Categories category;

    @Column(name = "price", precision = 15, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(name = "unit", length = 20, nullable = false)
    private String unit;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public String getCodeProduct() {
        return code;
    }

    public String getNameProduct() {
        return name;
    }

    public Categories getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getUnit() {
        return unit;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public Boolean isActive() {
        return active;
    }

    public void setCodeProduct(String code) {
        this.code = code;
    }

    public void setNameProduct(String name) {
        this.name = name;
    }

    public void setCategory(Categories category) {
        this.category = category;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}

