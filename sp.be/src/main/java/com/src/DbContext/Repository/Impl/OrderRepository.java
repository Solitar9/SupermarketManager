package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.Order.GetPagingOrderRequestDto;
import com.src.Entity.Order;
import com.src.Entity.OrderItem;
import com.src.Entity.Payment;
import com.src.Shared.Constant.OrderStatus;
import com.src.Shared.HttpRequest.BaseRequest.DateRange;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;
import java.util.List;

// Truy vấn đơn hàng, dòng hàng và lịch sử thanh toán
public class OrderRepository extends BaseRepository<Order> {

    // Điều kiện lọc dùng chung cho lấy danh sách và đếm
    private static final String PAGING_WHERE =
            " WHERE (:keyword IS NULL OR LOWER(o.code) LIKE :keyword)"
                    + " AND (cast(:fromDate as LocalDateTime) IS NULL OR o.createdAt >= :fromDate)"
                    + " AND (cast(:toDate as LocalDateTime) IS NULL OR o.createdAt < :toDate)";

    public OrderRepository(SpDbContext db) {
        super(db, Order.class);
    }

    // Danh sách đơn có lọc + phân trang, status = null là mọi trạng thái
    public List<Order> findPaging(GetPagingOrderRequestDto dto, OrderStatus status, DateRange range) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        TypedQuery<Order> query = db.entityManager()
                .createQuery("SELECT o FROM Order o LEFT JOIN FETCH o.createdBy" + PAGING_WHERE
                        + (status == null ? "" : " AND o.status = :status") + " ORDER BY o.id DESC", Order.class)
                .setParameter("keyword", keyword)
                .setParameter("fromDate", range.from())
                .setParameter("toDate", range.to());
        if (status != null) {
            query.setParameter("status", status);
        }
        return PagingExtension.paging(query, dto).getResultList();
    }

    // Đếm số đơn khớp điều kiện lọc
    public long countPaging(GetPagingOrderRequestDto dto, OrderStatus status, DateRange range) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        TypedQuery<Long> query = db.entityManager()
                .createQuery("SELECT COUNT(o) FROM Order o" + PAGING_WHERE + (status == null ? "" : " AND o.status = :status"), Long.class)
                .setParameter("keyword", keyword)
                .setParameter("fromDate", range.from())
                .setParameter("toDate", range.to());
        if (status != null) {
            query.setParameter("status", status);
        }
        return query.getSingleResult();
    }

    // Đếm số đơn có mã bắt đầu bằng prefix, dùng sinh mã tiếp theo
    public long countByCodePrefix(String prefix) {
        return db.entityManager()
                .createQuery("SELECT COUNT(o) FROM Order o WHERE o.code LIKE :prefix", Long.class)
                .setParameter("prefix", prefix + "%")
                .getSingleResult();
    }

    // Dòng hàng của đơn kèm mặt hàng, xếp theo id mặt hàng để khoá kho đúng thứ tự
    public List<OrderItem> findItemsByOrderId(Long orderId) {
        return db.entityManager()
                .createQuery("SELECT item FROM OrderItem item JOIN FETCH item.product p"
                        + " WHERE item.order.id = :orderId ORDER BY p.id ASC", OrderItem.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }

    // Lịch sử các lần thanh toán của đơn
    public List<Payment> findPaymentsByOrderId(Long orderId) {
        return db.entityManager()
                .createQuery("SELECT pay FROM Payment pay WHERE pay.order.id = :orderId ORDER BY pay.id ASC", Payment.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }
}
