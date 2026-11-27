package com.src.Service.Interface;

import com.src.Dto.Request.Category.CreateCategoryRequestDto;
import com.src.Dto.Request.Category.UpdateCategoryRequestDto;
import com.src.Dto.Request.Category.GetPagingCategoryRequestDto;
import com.src.Dto.Response.Category.GetCategoryResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;

public interface CategoryService {
    public GetCategoryResponseDto create(CreateCategoryRequestDto dto);

    public BaseResponsePagingDto<GetCategoryResponseDto> findPaging(GetPagingCategoryRequestDto dto);

    public GetCategoryResponseDto findById(Long id);
    public void deleteCategory (long id);
    public GetCategoryResponseDto update(Long id, UpdateCategoryRequestDto dto);
}
