package com.src.Dto.Request.Product;

import com.src.Entity.Category;

import com.src.Shared.Image.ImageRequestDto;
import java.math.BigDecimal;
import java.util.List;

public class UpdateProductRequestDto {
    // Không gửi thì giữ nguyên tag cũ
    private List<String> tags;
    private String name;
    private BigDecimal price;
    private String unit;
    private Long categoryId;
    // Không gửi thì giữ trạng thái cũ
    private Boolean active;
    // images là ảnh tải thêm, deletedImageIds là id các ảnh cần xoá. Không gửi thì giữ nguyên ảnh
    private List<ImageRequestDto> images;
    private List<Long> deletedImageIds;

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

    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
