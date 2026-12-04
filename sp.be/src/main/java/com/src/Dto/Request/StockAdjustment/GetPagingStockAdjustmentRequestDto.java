package com.src.Dto.Request.StockAdjustment;

import com.src.Shared.HttpRequest.BaseRequest.BaseRequestPagingDto; // đổi tên base paging class nếu dự án đặt tên khác

public class GetPagingStockAdjustmentRequestDto extends BaseRequestPagingDto {

    // Lọc lịch sử theo mặt hàng (product_id -> catalog.products.id). Để null nếu lấy toàn bộ.
    private Long productId;

    public GetPagingStockAdjustmentRequestDto() {
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}