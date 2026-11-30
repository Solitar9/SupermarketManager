package com.src.Service.Interface;

import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Dto.Response.Product.GetProductResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;

public interface ProductService {

    BaseResponsePagingDto<GetProductResponseDto> findPaging(GetPagingProductRequestDto dto);
}
