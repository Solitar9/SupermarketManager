package com.src.Service.Interface;

import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto;
import com.src.Dto.Response.StockAdjustment.GetStockAdjustmentResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;

public interface StockAdjustmentService {

    BaseResponsePagingDto<GetStockAdjustmentResponseDto> findPaging(GetPagingStockAdjustmentRequestDto dto);
}