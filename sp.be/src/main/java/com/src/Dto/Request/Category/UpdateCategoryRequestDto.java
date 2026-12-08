package com.src.Dto.Request.Category;

import com.src.Shared.Image.ImageRequestDto;

// Dữ liệu đầu vào khi sửa danh mục (tên và mô tả)
public class UpdateCategoryRequestDto {
    private String name;
    private String description;
    private ImageRequestDto image; // không bắt buộc, khi sửa mà bỏ trống thì giữ ảnh cũ

    public ImageRequestDto getImage() {
        return image;
    }

    public void setImage(ImageRequestDto image) {
        this.image = image;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
