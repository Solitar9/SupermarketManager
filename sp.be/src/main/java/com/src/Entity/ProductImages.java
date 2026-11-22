package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name ="product_images",schema = DbSchemas.CATALOG)
public class ProductImages extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ProductImages product;

    @Column(name = "object_key", nullable = false)
    private String objectKey;

    @Column(name = "sort_order", nullable = false)
    private String sortOrder;

    public ProductImages getProductImages() {
        return product;
    }

    public String getObjectKey() {
        return objectKey;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setProduct(ProductImages product) {
        this.product = product;
    }

    public void setObjectKey(String objectKey) {
        this.objectKey = objectKey;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }
}
