package com.src.Service.Interface;

import com.src.Dto.Response.Order.GetOrderDetailResponseDto;

public interface OrderService {
    GetOrderDetailResponseDto findById(Long id);
}