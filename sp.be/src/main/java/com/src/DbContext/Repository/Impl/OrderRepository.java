package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.Order;
import com.src.Entity.OrderItem;
import com.src.Entity.Payment;
import java.util.List;
import java.util.Optional;

// Truy vấn dữ liệu đơn hàng, dòng chi tiết đơn và lịch sử thanh toán
public class OrderRepository extends BaseRepository<Order> {

    // Khởi tạo repository đơn hàng với DB context
    public OrderRepository(SpDbContext db) {
        super(db, Order.class);
    }

    // Tìm đơn hàng theo id
    public Optional<Order> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        Order order = db.entityManager().find(Order.class, id);
        return Optional.ofNullable(order);
    }

    // Lấy danh sách dòng hàng thuộc đơn hàng kèm thông tin sản phẩm để tránh N+1 query
    public List<OrderItem> findItemsByOrderId(Long orderId) {
        return db.entityManager()
                .createQuery(
                        "SELECT item FROM OrderItem item "
                                + "JOIN FETCH item.product p "
                                + "WHERE item.order.id = :orderId "
                                + "ORDER BY item.id ASC",
                        OrderItem.class
                )
                .setParameter("orderId", orderId)
                .getResultList();
    }

    // Lấy lịch sử các lần thanh toán theo orderId, sắp xếp theo thời điểm tạo tăng dần
    public List<Payment> findPaymentsByOrderId(Long orderId) {
        return db.entityManager()
                .createQuery(
                        "SELECT pay FROM Payment pay "
                                + "WHERE pay.order.id = :orderId "
                                + "ORDER BY pay.createdAt ASC, pay.id ASC",
                        Payment.class
                )
                .setParameter("orderId", orderId)
                .getResultList();
    }
}