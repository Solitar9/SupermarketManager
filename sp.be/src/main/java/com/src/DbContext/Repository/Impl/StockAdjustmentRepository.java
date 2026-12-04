package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.Product;
import com.src.Entity.StockAdjustment;

public class StockAdjustmentRepository extends BaseRepository<StockAdjustment> {
    public StockAdjustmentRepository(SpDbContext db) {
        super(db, StockAdjustment.class);
    }

    //Truy vấn kiểm tra có điều chỉnh tồn kho nào thuộc về sản phẩm hay không
    public boolean isStockAdjusmentBelongToProduct(Product product) {
        return db.entityManager()
                .createQuery("SELECT COUNT(s) FROM StockAdjustment s WHERE s.product = :product", Long.class)
                .setParameter("product", product)
                .getSingleResult() > 0;
    }
}
