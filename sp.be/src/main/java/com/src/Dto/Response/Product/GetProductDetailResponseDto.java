package com.src.Dto.Response.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class GetProductDetailResponseDto {
    private Long id;
    private String code;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private String unit;
    private Integer stockQuantity;
    private Boolean active;
    private List<ProductImageResponseDto> images = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<ProductImageResponseDto> getImages() {
        return images;
    }

    public void setImages(List<ProductImageResponseDto> images) {
        this.images = images;
    }
}