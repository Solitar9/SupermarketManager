package com.src.Dto.Response.Category;

import com.src.Dto.Response.Product.ProductImageResponseDto;

import java.util.ArrayList;
import java.util.List;

public class GetCategoryResponseDto {
    private Long id;
    private String name;
    private String description;
    private List<ProductImageResponseDto> images = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public List<ProductImageResponseDto> getImages() {
        return images;
    }

    public void setImages(List<ProductImageResponseDto> images) {
        this.images = images;
    }
}