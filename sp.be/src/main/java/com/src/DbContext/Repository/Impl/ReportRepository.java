package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.ImportReceiptItem;
import com.src.Entity.OrderItem;
import com.src.Shared.Constant.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Lấy dữ liệu thô cho báo cáo, phần cộng dồn nằm ở ReportService
public class ReportRepository extends BaseRepository<OrderItem> {

    public ReportRepository(SpDbContext db) {
        super(db, OrderItem.class);
    }

    // Các dòng bán của đơn PAID, tính theo thời điểm thanh toán, kèm đơn, mặt hàng, danh mục
    public List<OrderItem> findPaidItems(LocalDateTime start, LocalDateTime end) {
        return db.entityManager()
                .createQuery("SELECT i FROM OrderItem i JOIN FETCH i.order o JOIN FETCH i.product p JOIN FETCH p.category"
                        + " WHERE o.status = :status AND o.paidAt >= :start AND o.paidAt < :end ORDER BY o.paidAt, i.id", OrderItem.class)
                .setParameter("status", OrderStatus.PAID)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    // Các dòng nhập hàng trong kỳ
    public List<ImportReceiptItem> findImportItems(LocalDateTime start, LocalDateTime end) {
        return db.entityManager()
                .createQuery("SELECT i FROM ImportReceiptItem i JOIN FETCH i.receipt r JOIN FETCH i.product"
                        + " WHERE r.createdAt >= :start AND r.createdAt < :end ORDER BY r.createdAt, i.id", ImportReceiptItem.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    // Giá trị hàng đang tồn của từng mặt hàng, tính theo giá nhập của từng lô
    public Map<Long, BigDecimal> sumStockValue() {
        Map<Long, BigDecimal> values = new HashMap<>();
        db.entityManager()
                .createQuery("SELECT l.product.id, SUM(l.importPrice * l.remainingQuantity) FROM StockLot l GROUP BY l.product.id", Object[].class)
                .getResultList()
                .forEach(row -> values.put((Long) row[0], (BigDecimal) row[1]));
        return values;
    }
}
