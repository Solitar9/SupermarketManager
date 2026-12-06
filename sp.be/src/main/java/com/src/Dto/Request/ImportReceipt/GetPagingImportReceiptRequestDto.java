package com.src.Dto.Request.ImportReceipt;

import com.src.Shared.HttpRequest.BaseRequest.BaseRequestPagingDto;

// Tham số lọc và phân trang danh sách phiếu nhập (fromDate, toDate theo định dạng yyyy-MM-dd)
public class GetPagingImportReceiptRequestDto extends BaseRequestPagingDto {

    private String fromDate;
    private String toDate;

    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate == null ? null : fromDate.trim();
    }

    public String getToDate() {
        return toDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate == null ? null : toDate.trim();
    }
}
