package com.src.Dto.Request.StockAdjustment;

import com.src.Shared.HttpRequest.BaseRequest.BaseRequestPagingDto; // đổi tên base paging class nếu dự án đặt tên khác

// Tham số lọc và phân trang lịch sử điều chỉnh tồn kho
public class GetPagingStockAdjustmentRequestDto extends BaseRequestPagingDto {

    private Long productId;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}