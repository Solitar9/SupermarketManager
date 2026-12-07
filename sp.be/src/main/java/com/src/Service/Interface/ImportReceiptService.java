package com.src.Service.Interface;

import com.src.Dto.Response.ImportReceipt.GetImportReceiptDetailResponseDto;

public interface ImportReceiptService {
    GetImportReceiptDetailResponseDto findById(Long id);
}