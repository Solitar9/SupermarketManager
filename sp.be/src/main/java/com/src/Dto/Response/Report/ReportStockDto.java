package com.src.Dto.Response.Report;

import java.math.BigDecimal;

// Nhập - bán - tồn của một mặt hàng
public class ReportStockDto {
    private String productCode;
    private String productName;
    private String categoryName;
    private String unit;
    private long imported;
    private long sold;
    private long adjusted;
    private int stockQuantity;
    private BigDecimal stockValue;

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

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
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

    public BigDecimal getStockValue() {
        return stockValue;
    }

    public void setStockValue(BigDecimal stockValue) {
        this.stockValue = stockValue;
    }
}
