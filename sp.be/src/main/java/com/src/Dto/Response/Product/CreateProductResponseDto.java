package com.src.Dto.Response.Product;

import com.src.Entity.Category;

import java.math.BigDecimal;
import java.util.List;

public class CreateProductResponseDto {
    private List<String> tags;

    // Id để FE gọi tiếp API khác, images để hiện ảnh vừa tải lên
    private Long id;
    private List<ProductImageResponseDto> images;
    private String code;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private String unit;
    private int stockQuantity = 0;
    private boolean active = true;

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

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
