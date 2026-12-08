package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.StockLot;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Truy vấn lô hàng trong kho
public class StockLotRepository extends BaseRepository<StockLot> {

    public StockLotRepository(SpDbContext db) {
        super(db, StockLot.class);
    }

    // Các lô còn hàng của mặt hàng theo thứ tự xuất: hạn gần nhất trước, hàng không có hạn sau cùng
    public List<StockLot> findAvailable(Long productId) {
        return db.entityManager()
                .createQuery("SELECT l FROM StockLot l WHERE l.product.id = :productId AND l.remainingQuantity > 0"
                        + " ORDER BY l.expiryDate ASC NULLS LAST, l.id ASC", StockLot.class)
                .setParameter("productId", productId)
                .getResultList();
    }

    // Lô nhập sau cùng của mặt hàng, dùng lấy giá vốn khi kiểm kê thấy dư hàng
    public Optional<StockLot> findLatest(Long productId) {
        return db.entityManager()
                .createQuery("SELECT l FROM StockLot l WHERE l.product.id = :productId ORDER BY l.id DESC", StockLot.class)
                .setParameter("productId", productId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

    // Hạn gần nhất của từng mặt hàng, chỉ tính lô còn hàng và có hạn
    public Map<Long, LocalDate> findNearestExpiry(List<Long> productIds) {
        Map<Long, LocalDate> result = new HashMap<>();
        if (productIds.isEmpty()) {
            return result;
        }
        db.entityManager()
                .createQuery("SELECT l.product.id, MIN(l.expiryDate) FROM StockLot l"
                        + " WHERE l.product.id IN :ids AND l.remainingQuantity > 0 AND l.expiryDate IS NOT NULL"
                        + " GROUP BY l.product.id", Object[].class)
                .setParameter("ids", productIds)
                .getResultList()
                .forEach(row -> result.put((Long) row[0], (LocalDate) row[1]));
        return result;
    }

    // Lô còn hàng có hạn trước ngày cho trước (gồm cả lô đã quá hạn)
    public List<StockLot> findExpiringBefore(LocalDate date) {
        return db.entityManager()
                .createQuery("SELECT l FROM StockLot l JOIN FETCH l.product p WHERE l.remainingQuantity > 0"
                        + " AND p.active = true AND l.expiryDate < :date ORDER BY l.expiryDate ASC", StockLot.class)
                .setParameter("date", date)
                .getResultList();
    }

    // Lô còn hàng đã nhập từ trước mốc thời gian cho trước
    public List<StockLot> findReceivedBefore(LocalDateTime time) {
        return db.entityManager()
                .createQuery("SELECT l FROM StockLot l JOIN FETCH l.product p WHERE l.remainingQuantity > 0"
                        + " AND p.active = true AND l.createdAt < :time ORDER BY l.createdAt ASC", StockLot.class)
                .setParameter("time", time)
                .getResultList();
    }
}
