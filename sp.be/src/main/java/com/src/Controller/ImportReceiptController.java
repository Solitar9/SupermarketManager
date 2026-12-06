package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Import.CreateImportReceiptRequestDto;
import com.src.Service.Interface.ImportReceiptService;

public class ImportReceiptController  extends BaseController {
    public ImportReceiptController(ImportReceiptService importReceiptService, AuthFilter authFilter) {
        super("/import-receipt", authFilter);

        //Post, thêm hóa đơn
        post("", true, CreateImportReceiptRequestDto.class,
                exchange -> importReceiptService.CreateImportReceipt(readBody(exchange, CreateImportReceiptRequestDto.class)));
    }
}
