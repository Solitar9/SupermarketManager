package com.src.Service.Interface;

import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;

public interface ImportReceiptService {

    BaseResponsePagingDto<GetImportReceiptResponseDto> findPaging(GetPagingImportReceiptRequestDto dto);
}
