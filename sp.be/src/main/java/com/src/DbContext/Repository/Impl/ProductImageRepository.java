package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.ProductImage;
import java.util.List;

public class ProductImageRepository extends BaseRepository<ProductImage> {

    public ProductImageRepository(SpDbContext db) {
        super(db, ProductImage.class);
    }

    public List<ProductImage> findByProductId(Long productId) {
        return db.entityManager()
                .createQuery(
                        "SELECT img FROM ProductImage img WHERE img.product.id = :productId ORDER BY img.sortOrder ASC, img.id ASC",
                        ProductImage.class
                )
                .setParameter("productId", productId)
                .getResultList();
    }
}