package com.src.Dto.Request.Product;

import com.src.Shared.HttpRequest.BaseRequest.BaseRequestPagingDto;

// Tham số lọc và phân trang danh sách mặt hàng
public class GetPagingProductRequestDto extends BaseRequestPagingDto {
    // Chỉ lấy mặt hàng có tag này
    private String tag;

    private Long categoryId;
    private Boolean active;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }
}
