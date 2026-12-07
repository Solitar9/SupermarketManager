package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Truy vấn số liệu doanh thu tổng hợp theo năm từ dữ liệu đơn hàng
public class DashboardRepository extends BaseRepository<Order> {

    // Khởi tạo repository dashboard với DB context
    public DashboardRepository(SpDbContext db) {
        super(db, Order.class);
    }

    // Lấy danh sách (năm, tổng doanh thu, số đơn) theo khoảng năm [fromYear, toYear]
    public List<Object[]> findYearlyRevenueRaw(int fromYear, int toYear) {
        LocalDateTime startDate = LocalDateTime.of(fromYear, 1, 1, 0, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(toYear, 12, 31, 23, 59, 59, 999_999_999);

        // Dùng COALESCE(o.paidAt, o.createdAt) để ưu tiên mốc thanh toán nếu có, fallback sang ngày tạo đơn
        return db.entityManager()
                .createQuery(
                        "SELECT FUNCTION('YEAR', COALESCE(o.paidAt, o.createdAt)), "
                                + "COALESCE(SUM(o.totalAmount), 0), "
                                + "COUNT(o.id) "
                                + "FROM Order o "
                                + "WHERE COALESCE(o.paidAt, o.createdAt) >= :startDate "
                                + "AND COALESCE(o.paidAt, o.createdAt) <= :endDate "
                                + "GROUP BY FUNCTION('YEAR', COALESCE(o.paidAt, o.createdAt)) "
                                + "ORDER BY FUNCTION('YEAR', COALESCE(o.paidAt, o.createdAt)) ASC",
                        Object[].class
                )
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }

    // Helper chuyển phần tử BigDecimal từ dòng kết quả truy vấn
    public static BigDecimal toBigDecimal(Object val) {
        if (val == null) {
            return BigDecimal.ZERO;
        }
        if (val instanceof BigDecimal bd) {
            return bd;
        }
        return new BigDecimal(val.toString());
    }
}