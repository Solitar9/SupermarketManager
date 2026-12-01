package com.src.Dto.Response.Product;

import com.src.Entity.Category;

import java.math.BigDecimal;

public class CreateProductResponseDto {

    private String code;
    private String name;
    private Category category;
    private BigDecimal price;
    private String unit;
    private int stockQuantity = 0;
    private boolean active = true;

    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }
    public void setCategory(Category category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getUnit() {
        return unit;
    }
    public void setUnit(String unit) {
        this.unit = unit;
    }
}
