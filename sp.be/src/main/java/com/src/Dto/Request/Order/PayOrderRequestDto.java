package com.src.Dto.Request.Order;

import java.math.BigDecimal;

// Thanh toán đơn: hiện hỗ trợ CASH
public class PayOrderRequestDto {
    private String method;
    private BigDecimal receivedAmount;

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public BigDecimal getReceivedAmount() {
        return receivedAmount;
    }

    public void setReceivedAmount(BigDecimal receivedAmount) {
        this.receivedAmount = receivedAmount;
    }
}
