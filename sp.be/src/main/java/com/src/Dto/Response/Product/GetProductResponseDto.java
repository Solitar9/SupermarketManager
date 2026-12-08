package com.src.Dto.Response.Product;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

// Thông tin mặt hàng trả về ở danh sách (kèm tên danh mục, tồn kho và ảnh đại diện)
public class GetProductResponseDto {
    private List<String> tags;

    private Long id;
    private String code;
    private String name;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private String unit;
    private int stockQuantity;
    private boolean active;
    private String thumbnailObjectKey;
    // Link xem ảnh đại diện, null khi mặt hàng chưa có ảnh
    private String thumbnailUrl;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getThumbnailObjectKey() {
        return thumbnailObjectKey;
    }

    public void setThumbnailObjectKey(String thumbnailObjectKey) {
        this.thumbnailObjectKey = thumbnailObjectKey;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    private int discountPercent;

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    // Giá bán sau khi trừ giảm giá
    private BigDecimal salePrice;

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    // Hạn gần nhất trong các lô còn hàng, null nếu không có hạn
    private LocalDate nearestExpiry;

    public LocalDate getNearestExpiry() {
        return nearestExpiry;
    }

    public void setNearestExpiry(LocalDate nearestExpiry) {
        this.nearestExpiry = nearestExpiry;
    }
}
