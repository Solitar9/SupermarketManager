package com.src.Dto.Request.Category;

// Dữ liệu đầu vào khi sửa danh mục (tên và mô tả)
public class UpdateCategoryRequestDto {
    private String name;
    private String description;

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
