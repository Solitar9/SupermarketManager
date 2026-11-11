package com.src.Shared.HttpRequest.BaseRequest;

import java.util.List;

// Kết quả phân trang: dữ liệu của trang hiện tại + tổng số bản ghi để FE tính số trang
public class BaseResponsePagingDto<T> {

    private List<T> items = List.of();
    private int totalItems;
    private Object customData; // dữ liệu thêm tùy API (vd tổng tiền), không có thì để null

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public Object getCustomData() {
        return customData;
    }

    public void setCustomData(Object customData) {
        this.customData = customData;
    }
}
