package com.src.Service.Interface;

import com.src.Dto.Request.StockAdjustment.CreateStockAdjustmentRequestDto;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto;
import com.src.Dto.Response.StockAdjustment.GetStockAdjustmentResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;

public interface StockAdjustmentService {
    // Lịch sử điều chỉnh tồn có lọc và phân trang
    BaseResponsePagingDto<GetStockAdjustmentResponseDto> findPaging(GetPagingStockAdjustmentRequestDto dto);

    // Ghi kết quả kiểm kê và đặt lại tồn kho
    GetStockAdjustmentResponseDto create(Long userId, CreateStockAdjustmentRequestDto dto);
}
