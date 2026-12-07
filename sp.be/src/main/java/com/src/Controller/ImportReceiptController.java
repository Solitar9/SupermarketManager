package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Service.Interface.ImportReceiptService;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Service.Interface.ImportReceiptService;
import com.src.Dto.Request.Import.CreateImportReceiptRequestDto;
import com.src.Service.Interface.ImportReceiptService;

public class ImportReceiptController  extends BaseController {
    public ImportReceiptController(ImportReceiptService importReceiptService, AuthFilter authFilter) {
        super("/import-receipt", authFilter);

        //Post, thêm hóa đơn
        post("", true, CreateImportReceiptRequestDto.class,
                exchange -> importReceiptService.CreateImportReceipt(readBody(exchange, CreateImportReceiptRequestDto.class)));
         // GET /api/import-receipts: lấy danh sách phiếu nhập có phân trang, tìm theo mã/nhà cung cấp, lọc khoảng ngày
        get("", true, GetPagingImportReceiptRequestDto.class,
                exchange -> importReceiptService.findPaging(readQuery(exchange, GetPagingImportReceiptRequestDto.class)));
         // GET : xem chi tiết 1 phiếu nhập kèm các dòng mặt hàng
        get("/{id}", true, exchange -> importReceiptService.findById(pathParamLong(exchange, "id")));
    }
}
