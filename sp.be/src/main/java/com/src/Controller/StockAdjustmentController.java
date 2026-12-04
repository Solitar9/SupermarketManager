package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto;
import com.src.Service.Interface.StockAdjustmentService;

// Các API lịch sử và điều chỉnh tồn kho, đường dẫn gốc /api/stock-adjustments
public class StockAdjustmentController extends BaseController {

    public StockAdjustmentController(StockAdjustmentService stockAdjustmentService, AuthFilter authFilter) {
        super("/stock-adjustments", authFilter);

        // GET /api/stock-adjustments: lấy lịch sử điều chỉnh tồn kho, lọc theo productId và phân trang
        get("", true, GetPagingStockAdjustmentRequestDto.class,
                exchange -> stockAdjustmentService.findPaging(
                        readQuery(exchange, GetPagingStockAdjustmentRequestDto.class)));
    }
}