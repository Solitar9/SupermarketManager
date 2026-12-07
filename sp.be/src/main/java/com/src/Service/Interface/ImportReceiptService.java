package com.src.Service.Interface;


import com.src.Dto.Request.Import.CreateImportReceiptRequestDto;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Dto.Response.Import.CreateImportReceiptResponseDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptDetailResponseDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;


public interface ImportReceiptService {
    public CreateImportReceiptResponseDto CreateImportReceipt(CreateImportReceiptRequestDto receiptDto);

    BaseResponsePagingDto<GetImportReceiptResponseDto> findPaging(GetPagingImportReceiptRequestDto dto);

    GetImportReceiptDetailResponseDto findById(Long id);
}

