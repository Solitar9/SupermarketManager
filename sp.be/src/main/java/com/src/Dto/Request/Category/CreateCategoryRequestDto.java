package com.src.Dto.Request.Category;

import com.src.Shared.Image.ImageRequestDto;

public class CreateCategoryRequestDto {

    private String name;
    private String description;
    private ImageRequestDto image; // không bắt buộc, khi sửa mà bỏ trống thì giữ ảnh cũ

    public ImageRequestDto getImage() {
        return image;
    }

    public void setImage(ImageRequestDto image) {
        this.image = image;
    }


    public String getName(){ //lấy tên danh mục
        return name;
    }

    public void setName(String name) { //tạo tên cho danh mục hàng mới(hoặc thay đổi tên danh mục hàng cũ)
        this.name = name;
    }

    public String getDescription() {  //lấy mô tả của danh mục hàng
        return description;
    }

    public void setDescription(String description) { //Tạo mô tả cho danh mục hàng
        this.description = description;
    }
}
