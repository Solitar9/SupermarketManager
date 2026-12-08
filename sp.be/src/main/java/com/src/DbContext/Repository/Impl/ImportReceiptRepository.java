package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Entity.ImportReceipt;
import com.src.Entity.ImportReceiptItem;
import com.src.Shared.HttpRequest.BaseRequest.DateRange;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class ImportReceiptRepository extends BaseRepository<ImportReceipt> {

    // Điều kiện lọc dùng chung cho lấy danh sách và đếm. cast để PostgreSQL biết kiểu khi tham số null
    private static final String PAGING_WHERE =
            " WHERE (:keyword IS NULL OR LOWER(r.code) LIKE :keyword OR LOWER(r.supplierName) LIKE :keyword)"
                    + " AND (cast(:fromDate as LocalDateTime) IS NULL OR r.createdAt >= :fromDate)"
                    + " AND (cast(:toDate as LocalDateTime) IS NULL OR r.createdAt < :toDate)";

    public ImportReceiptRepository(SpDbContext db) {
        super(db, ImportReceipt.class);
    }

    // Lấy danh sách phiếu nhập có lọc + phân trang, kèm người lập
    public List<ImportReceipt> findPaging(GetPagingImportReceiptRequestDto dto, DateRange range) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        TypedQuery<ImportReceipt> query = db.entityManager()
                .createQuery("SELECT r FROM ImportReceipt r LEFT JOIN FETCH r.createdBy" + PAGING_WHERE + " ORDER BY r.id DESC", ImportReceipt.class)
                .setParameter("keyword", keyword)
                .setParameter("fromDate", range.from())
                .setParameter("toDate", range.to());
        return PagingExtension.paging(query, dto).getResultList();
    }

    // Đếm số phiếu khớp điều kiện lọc
    public long countPaging(GetPagingImportReceiptRequestDto dto, DateRange range) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        return db.entityManager()
                .createQuery("SELECT COUNT(r) FROM ImportReceipt r" + PAGING_WHERE, Long.class)
                .setParameter("keyword", keyword)
                .setParameter("fromDate", range.from())
                .setParameter("toDate", range.to())
                .getSingleResult();
    }

    // Các dòng của 1 phiếu kèm mặt hàng
    public List<ImportReceiptItem> findItemsByReceiptId(Long receiptId) {
        return db.entityManager()
                .createQuery("SELECT item FROM ImportReceiptItem item JOIN FETCH item.product"
                        + " WHERE item.receipt.id = :receiptId ORDER BY item.id ASC", ImportReceiptItem.class)
                .setParameter("receiptId", receiptId)
                .getResultList();
    }

    // Đếm số phiếu có mã bắt đầu bằng prefix, dùng sinh mã tiếp theo
    public long countByCodePrefix(String prefix) {
        return db.entityManager()
                .createQuery("SELECT COUNT(r) FROM ImportReceipt r WHERE r.code LIKE :prefix", Long.class)
                .setParameter("prefix", prefix + "%")
                .getSingleResult();
    }
}
