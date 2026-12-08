package com.src.Service.Interface;

import com.src.Dto.Request.ImportReceipt.CreateImportReceiptRequestDto;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptDetailResponseDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;

public interface ImportReceiptService {
    // Danh sách phiếu nhập có lọc và phân trang
    BaseResponsePagingDto<GetImportReceiptResponseDto> findPaging(GetPagingImportReceiptRequestDto dto);

    // Chi tiết phiếu nhập kèm các dòng
    GetImportReceiptDetailResponseDto findById(Long id);

    // Tạo phiếu nhập, thêm lô và cộng tồn kho
    GetImportReceiptDetailResponseDto create(Long userId, CreateImportReceiptRequestDto dto);
}
