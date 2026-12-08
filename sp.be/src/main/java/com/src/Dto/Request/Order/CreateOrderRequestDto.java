package com.src.Dto.Request.Order;

import java.util.List;

// Đơn hàng mới
public class CreateOrderRequestDto {
    private List<CreateOrderItemRequestDto> items;

    public List<CreateOrderItemRequestDto> getItems() {
        return items;
    }

    public void setItems(List<CreateOrderItemRequestDto> items) {
        this.items = items;
    }
}
