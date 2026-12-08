package com.src.DbContext.Repository.Impl;

import com.src.Shared.Constant.PaymentStatus;
import java.time.LocalDateTime;
import java.util.List;
import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.Payment;

public class PaymentRepository extends BaseRepository<Payment> {

    public PaymentRepository(SpDbContext db) {
        super(db, Payment.class);
    }

    // Đơn có lần thanh toán đang chờ đã quá hạn, dùng cho job quét
    public List<Long> findExpiredOrderIds(LocalDateTime now) {
        return db.entityManager()
                .createQuery("SELECT DISTINCT p.order.id FROM Payment p WHERE p.status = :status AND p.expiredAt < :now", Long.class)
                .setParameter("status", PaymentStatus.PENDING)
                .setParameter("now", now)
                .getResultList();
    }
}
