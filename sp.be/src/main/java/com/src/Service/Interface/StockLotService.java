package com.src.Service.Interface;

import com.src.Entity.ImportReceiptItem;
import com.src.Entity.Product;
import java.math.BigDecimal;
import java.time.LocalDate;

// Quản lý lô hàng. Chỉ đổi lô, tồn kho của mặt hàng do nơi gọi cập nhật trong cùng transaction
public interface StockLotService {
    // Thêm 1 lô mới vào kho, receiptItem = null khi không đến từ phiếu nhập
    void receive(Product product, int quantity, BigDecimal importPrice, LocalDate expiryDate, ImportReceiptItem receiptItem);

    // Xuất hàng khỏi các lô theo hạn gần nhất trước, trả về tổng giá vốn đã xuất
    BigDecimal consume(Long productId, int quantity);
}
