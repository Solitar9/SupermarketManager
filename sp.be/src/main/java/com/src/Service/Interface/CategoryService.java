package com.src.Service.Interface;

import com.src.Dto.Request.Category.CreateCategoryRequestDto;
import com.src.Dto.Response.Category.GetCategoryResponseDto;

public interface CategoryService {
    public GetCategoryResponseDto create(CreateCategoryRequestDto dto);
}
