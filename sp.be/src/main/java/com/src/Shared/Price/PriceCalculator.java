package com.src.Shared.Price;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Tính giá bán sau giảm, dùng chung cho danh sách mặt hàng và lúc tạo đơn
public final class PriceCalculator {

    private PriceCalculator() {
    }

    // Làm tròn tới đồng, thấp nhất là 1 đồng
    public static BigDecimal salePrice(BigDecimal price, int discountPercent) {
        if (discountPercent <= 0) {
            return price;
        }
        return price.multiply(BigDecimal.valueOf(100 - discountPercent))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                .max(BigDecimal.ONE);
    }
}
