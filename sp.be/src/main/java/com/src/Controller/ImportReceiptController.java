package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.ImportReceipt.CreateImportReceiptRequestDto;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Service.Interface.ImportReceiptService;

// Các API phiếu nhập, đường dẫn gốc /api/import-receipts
public class ImportReceiptController extends BaseController {
    public ImportReceiptController(ImportReceiptService importReceiptService, AuthFilter authFilter) {
        super("/import-receipts", authFilter);

        // GET /api/import-receipts: danh sách phiếu nhập, tìm theo mã/nhà cung cấp, lọc khoảng ngày
        get("", true, GetPagingImportReceiptRequestDto.class,
                exchange -> importReceiptService.findPaging(readQuery(exchange, GetPagingImportReceiptRequestDto.class)));

        // GET /api/import-receipts/{id}: chi tiết phiếu kèm các dòng
        get("/{id}", true, exchange -> importReceiptService.findById(pathParamLong(exchange, "id")));

        // POST /api/import-receipts: tạo phiếu nhập và cộng tồn kho
        post("", true, CreateImportReceiptRequestDto.class,
                exchange -> importReceiptService.create(currentUserId(exchange), readBody(exchange, CreateImportReceiptRequestDto.class)));
    }
}
