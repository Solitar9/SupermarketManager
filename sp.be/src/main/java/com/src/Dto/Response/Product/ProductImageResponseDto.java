package com.src.Dto.Response.Product;

import java.time.Instant; // hoặc LocalDateTime tùy Entity của bạn

public class ProductImageResponseDto {
    private Long id;
    private String objectKey;
    private Integer sortOrder;
    // Đã thêm: link xem ảnh, có hạn nên tạo mới mỗi lần trả về
    private String url;

    // Đã thêm: getter, setter cho url
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getObjectKey() {
        return objectKey;
    }

    public void setObjectKey(String objectKey) {
        this.objectKey = objectKey;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}