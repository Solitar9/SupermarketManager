package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.ImportReceipt;
import com.src.Entity.ImportReceiptItem;
import java.util.List;
import java.util.Optional;
import com.src.Dto.Request.ImportReceipt.GetPagingImportReceiptRequestDto;
import com.src.Entity.ImportReceipt;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import com.src.Entity.ImportReceipt;
import jakarta.persistence.TypedQuery;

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

    // Lấy danh sách phiếu nhập có lọc + phân trang, LEFT JOIN FETCH createdBy để tránh N+1 query
    public List<ImportReceipt> findPaging(GetPagingImportReceiptRequestDto dto, LocalDateTime fromDate, LocalDateTime toDate) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        TypedQuery<ImportReceipt> query = db.entityManager()
                .createQuery(
                        "SELECT r FROM ImportReceipt r LEFT JOIN FETCH r.createdBy u"
                                + " WHERE (:keyword IS NULL OR LOWER(r.code) LIKE :keyword OR LOWER(r.supplierName) LIKE :keyword)"
                                + " AND (:fromDate IS NULL OR r.createdAt >= :fromDate)"
                                + " AND (:toDate IS NULL OR r.createdAt < :toDate)"
                                + " ORDER BY r.id DESC",
                        ImportReceipt.class)
                .setParameter("keyword", keyword)
                .setParameter("fromDate", fromDate)
                .setParameter("toDate", toDate);
        return PagingExtension.paging(query, dto).getResultList();
    }

    // Đếm tổng số phiếu nhập khớp điều kiện lọc để FE tính số trang
    public long countPaging(GetPagingImportReceiptRequestDto dto, LocalDateTime fromDate, LocalDateTime toDate) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        return db.entityManager()
                .createQuery(
                        "SELECT COUNT(r) FROM ImportReceipt r"
                                + " WHERE (:keyword IS NULL OR LOWER(r.code) LIKE :keyword OR LOWER(r.supplierName) LIKE :keyword)"
                                + " AND (:fromDate IS NULL OR r.createdAt >= :fromDate)"
                                + " AND (:toDate IS NULL OR r.createdAt < :toDate)",
                        Long.class)
                .setParameter("keyword", keyword)
                .setParameter("fromDate", fromDate)
                .setParameter("toDate", toDate)
                .getSingleResult();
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
