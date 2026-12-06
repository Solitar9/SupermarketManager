package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.ImportReceipt;
import com.src.Entity.ImportReceiptItem;
import com.src.Entity.Product;

public class ImportReceiptItemRepository extends BaseRepository<ImportReceiptItem> {
    public ImportReceiptItemRepository(SpDbContext db) {
        super(db, ImportReceiptItem.class);
    }

    //Truy vấn kiểm tra có dòng phiếu nhập nào chứa sản phẩm cho trước hay không
    public boolean isProductIdExist(Product product) {
        return db.entityManager()
                .createQuery("SELECT COUNT(i) FROM ImportReceiptItem i WHERE i.product = :product", Long.class)
                .setParameter("product", product)
                .getSingleResult() > 0;
    }
    public boolean isProductIdExistInReceipt(Product product, ImportReceipt receipt) {
        return db.entityManager()
                .createQuery("SELECT COUNT(i) FROM ImportReceiptItem i WHERE i.product = :product AND i.receipt = :receipt", Long.class)
                .setParameter("product", product)
                .setParameter("receipt", receipt)
                .getSingleResult() > 0;
    }

    //Truy vấn kiểm tra hóa đơn có id đã biết
}
