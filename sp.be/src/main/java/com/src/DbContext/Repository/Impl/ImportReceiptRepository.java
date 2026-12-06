package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.ImportReceipt;
import jakarta.persistence.TypedQuery;

public class ImportReceiptRepository extends BaseRepository<ImportReceipt> {
    public ImportReceiptRepository(SpDbContext db) {
        super(db, ImportReceipt.class);
    }

    //Truy vấn kiểm tra xem mã hóa đơn có bị trùng hay không
    public boolean receiptExistedByCode(Long id, String code) {
        String jpql = "SELECT COUNT(r) FROM ImportReceipt r WHERE r.code = :code"
                + (id != null ? " AND r.id <> :id" : "");
        TypedQuery<Long> query = db.entityManager().createQuery(jpql, Long.class)
                .setParameter("code", code);
        if(id != null) {
            query.setParameter("id", id);
        }
        return query.getSingleResult() > 0;
    }

}
