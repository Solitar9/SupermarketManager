package com.src.Service.Interface;

import com.src.Dto.Response.Product.GetProductDetailResponseDto;

public interface ProductService {
    public GetProductDetailResponseDto findById(Long id);
}
