package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

// Ảnh của mặt hàng (một mặt hàng có thể có nhiều ảnh). Bảng catalog.product_images
@Entity
@Table(name = "product_images", schema = DbSchemas.CATALOG)
@Check(constraints = "sortOrder >= 0") // số lượng nhập vào ko âm
public class ProductImage extends BaseEntity {

    // Mặt hàng sở hữu ảnh này. Xoá mặt hàng thì xoá luôn toàn bộ ảnh đi kèm (CASCADE)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productId", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Product product;

    // Đường dẫn định danh (key) duy nhất của file ảnh lưu trên MinIO
    @Column(nullable = false, unique = true, length = 500)
    private String objectKey;

    // Thứ tự hiển thị của ảnh (số nhỏ nhất được chọn làm ảnh đại diện chính)
    @Column(nullable = false)
    private int sortOrder;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getObjectKey() {
        return objectKey;
    }

    public void setObjectKey(String objectKey) {
        this.objectKey = objectKey;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}