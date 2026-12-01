package com.src.Service.Interface;

import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Dto.Response.Product.GetProductResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Dto.Request.Category.CreateCategoryRequestDto;
import com.src.Dto.Request.Product.CreateProductRequestDto;
import com.src.Dto.Request.Product.UpdateProductRequestDto;
import com.src.Dto.Response.Product.CreateProductResponseDto;
import com.src.Dto.Response.Product.UpdateProductResponseDto;
import com.src.Entity.Product;

public interface ProductService {
    public CreateProductResponseDto createProduct(CreateProductRequestDto dto);

    public UpdateProductResponseDto updateProduct(Long id, UpdateProductRequestDto dto);
    
    BaseResponsePagingDto<GetProductResponseDto> findPaging(GetPagingProductRequestDto dto);
}
