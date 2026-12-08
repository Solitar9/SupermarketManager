package com.src.Dto.Response.Product;

import com.src.Entity.Category;

import java.math.BigDecimal;
import java.util.List;

public class UpdateProductResponseDto {
    private List<String> tags;
    // Id và danh sách ảnh sau khi sửa
    private Long id;
    private List<ProductImageResponseDto> images;
    private String name;
    private BigDecimal price;
    private String unit;
    private Long categoryId;
    private boolean active;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public List<ProductImageResponseDto> getImages() {
        return images;
    }
    public void setImages(List<ProductImageResponseDto> images) {
        this.images = images;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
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

    public Long getCategoryId() {
        return categoryId;
    }
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public boolean getActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
