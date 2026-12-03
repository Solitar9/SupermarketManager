package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.ProductImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    // Đã thêm: xoá 1 dòng ảnh (file trên kho do service xoá)
    public void delete(ProductImage image) {
        db.entityManager().remove(image);
    }

    // Lấy ảnh đại diện (sortOrder nhỏ nhất) cho toàn bộ danh sách productIds trong 1 query
    public Map<Long, String> findThumbnailKeys(List<Long> productIds) {
        Map<Long, String> thumbnails = new HashMap<>();
        if (productIds == null || productIds.isEmpty()) {
            return thumbnails;
        }
        List<Object[]> rows = db.entityManager()
                .createQuery(
                        "SELECT pi.product.id, pi.objectKey FROM ProductImage pi "
                                + "WHERE pi.product.id IN :productIds "
                                + "ORDER BY pi.sortOrder ASC, pi.id ASC",
                        Object[].class)
                .setParameter("productIds", productIds)
                .getResultList();
        for (Object[] row : rows) {
            thumbnails.putIfAbsent((Long) row[0], (String) row[1]);
        }
        return thumbnails;
    }
}