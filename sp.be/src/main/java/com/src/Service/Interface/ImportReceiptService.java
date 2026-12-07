package com.src.Service.Interface;

<<<<<<< HEAD
import com.src.Dto.Response.ImportReceipt.GetImportReceiptDetailResponseDto;

public interface ImportReceiptService {
    GetImportReceiptDetailResponseDto findById(Long id);
}
=======
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Dto.Response.ImportReceipt.GetImportReceiptResponseDto;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Dto.Request.Import.CreateImportReceiptRequestDto;
import com.src.Dto.Response.Import.CreateImportReceiptResponseDto;

public interface ImportReceiptService {
    public CreateImportReceiptResponseDto CreateImportReceipt(CreateImportReceiptRequestDto receiptDto);
    BaseResponsePagingDto<GetImportReceiptResponseDto> findPaging(GetPagingImportReceiptRequestDto dto);
}
>>>>>>> 849d9825ff8251b817586ed96f12033bfd57428e
