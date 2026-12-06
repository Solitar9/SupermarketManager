package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Service.Interface.ImportReceiptService;

// Điều phối endpoint chi tiết phiếu nhập hàng
public class ImportReceiptController extends BaseController {

    public ImportReceiptController(ImportReceiptService importReceiptService, AuthFilter authFilter) {
        super("/import-receipts", authFilter);

        // GET : xem chi tiết 1 phiếu nhập kèm các dòng mặt hàng
        get("/{id}", true, exchange -> importReceiptService.findById(pathParamLong(exchange, "id")));
    }
}