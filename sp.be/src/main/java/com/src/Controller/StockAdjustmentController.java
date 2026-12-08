package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.StockAdjustment.CreateStockAdjustmentRequestDto;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto;
import com.src.Service.Interface.StockAdjustmentService;

// Các API kiểm kê, đường dẫn gốc /api/stock-adjustments
public class StockAdjustmentController extends BaseController {
    public StockAdjustmentController(StockAdjustmentService stockAdjustmentService, AuthFilter authFilter) {
        super("/stock-adjustments", authFilter);

        // GET /api/stock-adjustments: lịch sử điều chỉnh tồn, lọc theo mặt hàng
        get("", true, GetPagingStockAdjustmentRequestDto.class,
                exchange -> stockAdjustmentService.findPaging(readQuery(exchange, GetPagingStockAdjustmentRequestDto.class)));

        // POST /api/stock-adjustments: ghi số đếm thực tế và lý do
        post("", true, CreateStockAdjustmentRequestDto.class,
                exchange -> stockAdjustmentService.create(currentUserId(exchange), readBody(exchange, CreateStockAdjustmentRequestDto.class)));
    }
}
