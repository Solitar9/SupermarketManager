package com.src.Dto.Response.Order;

import java.math.BigDecimal;

// DTO đại diện cho từng dòng mặt hàng trong chi tiết đơn hàng
public class GetOrderItemResponseDto {
    private Long id; // ID dòng chi tiết đơn hàng
    private Long productId; // ID sản phẩm
    private String productCode; // Mã sản phẩm
    private String productName; // Tên sản phẩm (ưu tiên snapshot trên order_items hoặc từ catalog.products)
    private String unit; // Đơn vị tính của sản phẩm
    private Integer quantity; // Số lượng mua
    private BigDecimal unitPrice; // Đơn giá tại thời điểm đặt hàng
    private BigDecimal totalPrice; // Thành tiền của dòng hàng (quantity * unitPrice)

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
}