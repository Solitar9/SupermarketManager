package com.src.Dto.Response.Dashboard;

// Nhập, bán, điều chỉnh và tồn hiện tại của một mặt hàng
public class GetProductMovementResponseDto {
    private Long productId;
    private String productCode;
    private String productName;
    private String unit;
    private long imported;
    private long sold;
    private long adjusted;
    private int stockQuantity;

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

    public long getImported() {
        return imported;
    }

    public void setImported(long imported) {
        this.imported = imported;
    }

    public long getSold() {
        return sold;
    }

    public void setSold(long sold) {
        this.sold = sold;
    }

    public long getAdjusted() {
        return adjusted;
    }

    public void setAdjusted(long adjusted) {
        this.adjusted = adjusted;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
}
