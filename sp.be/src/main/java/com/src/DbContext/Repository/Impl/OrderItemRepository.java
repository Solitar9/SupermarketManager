package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.OrderItem;
import com.src.Entity.Product;

public class OrderItemRepository extends BaseRepository<OrderItem> {
    public OrderItemRepository(SpDbContext db) {
        super(db, OrderItem.class);
    }

    //Truy vấn kiểm tra xem có dòng đơn hàng nào chứa sản phẩm đã cho hay không
    public boolean isProductExistInOrder(Product product) {
        return db.entityManager()
                .createQuery("SELECT COUNT(o) FROM OrderItem o WHERE o.product = :product", Long.class)
                .setParameter("product", product)
                .getSingleResult() > 0;
    }
}
