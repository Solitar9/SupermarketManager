package com.src.Entity;

public final class OrderEnums {
    private OrderEnums() {
    }

    public enum OrderStatus {
        PENDING,    // Chờ xử lý / chờ thanh toán
        PAID,       // Đã thanh toán
        COMPLETED,  // Đã hoàn tất
        CANCELLED   // Đã huỷ
    }
    public enum PaymentMethod {
        CASH,         // Tiền mặt
        BANKTRANSFER, // Chuyển khoản ngân hàng
        CARD,         // Thẻ
        EWALLET       // Ví điện tử
    }
    public enum PaymentStatus {
        PENDING,   // Chờ thanh toán
        PAID,      // Đã thanh toán
        FAILED,    // Thanh toán thất bại
        EXPIRED,   // Hết hạn thanh toán
        CANCELLED  // Đã huỷ
    }
}
