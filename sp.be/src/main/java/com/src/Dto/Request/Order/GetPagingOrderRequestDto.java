package com.src.Dto.Request.Order;

import com.src.Shared.HttpRequest.BaseRequest.BaseRequestPagingDto;

// Lọc và phân trang đơn hàng, tìm theo mã
public class GetPagingOrderRequestDto extends BaseRequestPagingDto {
    private String status;
    private String fromDate;
    private String toDate;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public String getToDate() {
        return toDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate;
    }
}
