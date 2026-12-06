package com.src.Service.Interface;

import com.src.Dto.Request.Import.CreateImportReceiptRequestDto;
import com.src.Dto.Response.Import.CreateImportReceiptResponseDto;

public interface ImportReceiptService {
    public CreateImportReceiptResponseDto CreateImportReceipt(CreateImportReceiptRequestDto receiptDto);
}
