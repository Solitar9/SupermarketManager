package com.src.Dto.Request.Product;

import com.src.Entity.Category;
import com.src.Shared.Image.ImageRequestDto;
import java.math.BigDecimal;
import java.util.List;

public class CreateProductRequestDto {
    private String code;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private String unit;
    private int stockQuantity = 0;
    private boolean active = true;
    // Đã thêm: ảnh của mặt hàng, không bắt buộc, ảnh đầu tiên làm ảnh đại diện
    private List<ImageRequestDto> images;

    // Đã thêm: getter, setter cho images
    public List<ImageRequestDto> getImages() {
        return images;
    }
    public void setImages(List<ImageRequestDto> images) {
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
    public void setCategoryId(Category category) {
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

}
