package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.OrderItem;
import com.src.Entity.Product;

public class OrderItemRepository extends BaseRepository<OrderItem> {

    public OrderItemRepository(SpDbContext db) {
        super(db, OrderItem.class);
    }

    // Mặt hàng đã nằm trong chứng từ nào chưa
    public boolean existsByProduct(Product product) {
        return db.entityManager()
                .createQuery("SELECT COUNT(i) FROM OrderItem i WHERE i.product = :product", Long.class)
                .setParameter("product", product)
                .getSingleResult() > 0;
    }
}
