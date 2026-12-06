package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Service.Interface.ImportReceiptService;

// Các API quản lý phiếu nhập kho, đường dẫn gốc /api/import-receipts
public class ImportReceiptController extends BaseController {

    public ImportReceiptController(ImportReceiptService importReceiptService, AuthFilter authFilter) {
        super("/import-receipts", authFilter);

        // GET /api/import-receipts: lấy danh sách phiếu nhập có phân trang, tìm theo mã/nhà cung cấp, lọc khoảng ngày
        get("", true, GetPagingImportReceiptRequestDto.class,
                exchange -> importReceiptService.findPaging(readQuery(exchange, GetPagingImportReceiptRequestDto.class)));
    }
}
