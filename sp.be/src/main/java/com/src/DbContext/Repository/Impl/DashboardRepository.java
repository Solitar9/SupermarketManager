package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.Order;
import com.src.Shared.Constant.OrderStatus;
import com.src.Shared.HttpRequest.BaseRequest.DateRange;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Truy vấn tổng hợp cho thống kê. Doanh thu chỉ tính đơn PAID theo thời điểm thanh toán
public class DashboardRepository extends BaseRepository<Order> {

    public DashboardRepository(SpDbContext db) {
        super(db, Order.class);
    }

    // Mỗi dòng (tháng hoặc năm, doanh thu, số đơn). part chỉ nhận "month" hoặc "year" do service truyền
    public List<Object[]> findRevenue(String part, LocalDateTime start, LocalDateTime end) {
        return db.entityManager()
                .createQuery("SELECT extract(" + part + " from o.paidAt), SUM(o.totalAmount), COUNT(o) FROM Order o"
                        + " WHERE o.status = :status AND o.paidAt >= :start AND o.paidAt < :end"
                        + " GROUP BY extract(" + part + " from o.paidAt)", Object[].class)
                .setParameter("status", OrderStatus.PAID)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    // Giá vốn hàng đã bán theo từng tháng hoặc năm, dùng tính lãi gộp
    public Map<Integer, BigDecimal> findCost(String part, LocalDateTime start, LocalDateTime end) {
        Map<Integer, BigDecimal> costs = new HashMap<>();
        db.entityManager()
                .createQuery("SELECT extract(" + part + " from i.order.paidAt), SUM(i.costAmount) FROM OrderItem i"
                        + " WHERE i.order.status = :status AND i.order.paidAt >= :start AND i.order.paidAt < :end"
                        + " GROUP BY extract(" + part + " from i.order.paidAt)", Object[].class)
                .setParameter("status", OrderStatus.PAID)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList()
                .forEach(row -> costs.put(((Number) row[0]).intValue(), (BigDecimal) row[1]));
        return costs;
    }

    // Tổng số lượng nhập theo mặt hàng trong khoảng ngày
    public Map<Long, Long> sumImported(DateRange range) {
        return sumByProduct("SELECT i.product.id, SUM(i.quantity) FROM ImportReceiptItem i"
                + " WHERE i.createdAt >= :start AND i.createdAt < :end GROUP BY i.product.id", range);
    }

    // Tổng số lượng đã bán (đơn PAID) theo mặt hàng
    public Map<Long, Long> sumSold(DateRange range) {
        return sumByProduct("SELECT i.product.id, SUM(i.quantity) FROM OrderItem i"
                + " WHERE i.order.status = com.src.Shared.Constant.OrderStatus.PAID"
                + " AND i.order.paidAt >= :start AND i.order.paidAt < :end GROUP BY i.product.id", range);
    }

    // Tổng chênh lệch kiểm kê (sau - trước) theo mặt hàng
    public Map<Long, Long> sumAdjusted(DateRange range) {
        return sumByProduct("SELECT sa.product.id, SUM(sa.quantityAfter - sa.quantityBefore) FROM StockAdjustment sa"
                + " WHERE sa.createdAt >= :start AND sa.createdAt < :end GROUP BY sa.product.id", range);
    }

    // Chạy câu tổng hợp (productId, tổng), đầu khoảng ngày bỏ trống thì lấy toàn bộ
    protected Map<Long, Long> sumByProduct(String jpql, DateRange range) {
        Map<Long, Long> sums = new HashMap<>();
        db.entityManager()
                .createQuery(jpql, Object[].class)
                .setParameter("start", range.from() == null ? LocalDateTime.of(2000, 1, 1, 0, 0) : range.from())
                .setParameter("end", range.to() == null ? LocalDateTime.of(2100, 1, 1, 0, 0) : range.to())
                .getResultList()
                .forEach(row -> sums.put((Long) row[0], ((Number) row[1]).longValue()));
        return sums;
    }
}
