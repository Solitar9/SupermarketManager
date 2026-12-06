package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.ImportReceipt;
import com.src.Entity.ImportReceiptItem;
import java.util.List;
import java.util.Optional;

public class ImportReceiptRepository extends BaseRepository<ImportReceipt> {

    public ImportReceiptRepository(SpDbContext db) {
        super(db, ImportReceipt.class);
    }

    public Optional<ImportReceipt> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        ImportReceipt receipt = db.entityManager().find(ImportReceipt.class, id);
        return Optional.ofNullable(receipt);
    }

    public List<ImportReceiptItem> findItemsByReceiptId(Long receiptId) {
        return db.entityManager()
                .createQuery(
                        "SELECT item FROM ImportReceiptItem item "
                                + "JOIN FETCH item.product p "
                                + "WHERE item.receipt.id = :receiptId "
                                + "ORDER BY item.id ASC",
                        ImportReceiptItem.class
                )
                .setParameter("receiptId", receiptId)
                .getResultList();
    }
}