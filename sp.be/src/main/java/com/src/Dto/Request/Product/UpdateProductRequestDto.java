package com.src.Dto.Request.Product;

import com.src.Entity.Category;

import com.src.Shared.Image.ImageRequestDto;
import java.math.BigDecimal;
import java.util.List;

public class UpdateProductRequestDto {
    private String name;
    private BigDecimal price;
    private String unit;
    private Long categoryId;
    private boolean active;
    // Đã thêm: images là ảnh tải thêm, deletedImageIds là id các ảnh cần xoá. Không gửi thì giữ nguyên ảnh
    private List<ImageRequestDto> images;
    private List<Long> deletedImageIds;

    // Đã thêm: getter, setter cho images và deletedImageIds
    public List<ImageRequestDto> getImages() {
        return images;
    }
    public void setImages(List<ImageRequestDto> images) {
        this.images = images;
    }

    public List<Long> getDeletedImageIds() {
        return deletedImageIds;
    }
    public void setDeletedImageIds(List<Long> deletedImageIds) {
        this.deletedImageIds = deletedImageIds;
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
}
