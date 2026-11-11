package com.src.DbContext.Persistence.Db;

import com.src.Shared.Config.AppConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.Map;
import java.util.function.Supplier;

// Quản lý kết nối DB, cả app chỉ có 1 đối tượng (getInstance).
// Mỗi transaction dùng 1 EntityManager, lưu riêng theo từng luồng (ThreadLocal) để repository lấy ra dùng
public final class SpDbContext {

    private static final String PERSISTENCE_UNIT = "supermarket";
    private static final SpDbContext INSTANCE = new SpDbContext();

    private final EntityManagerFactory factory;
    private final ThreadLocal<EntityManager> current = new ThreadLocal<>();

    private SpDbContext() {
        Map<String, Object> connection = Map.of(
                "jakarta.persistence.jdbc.url", AppConfig.get("db.url"),
                "jakarta.persistence.jdbc.user", AppConfig.get("db.username"),
                "jakarta.persistence.jdbc.password", AppConfig.get("db.password"));
        this.factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, connection);
    }

    public static SpDbContext getInstance() {
        return INSTANCE;
    }

    public EntityManager entityManager() {
        EntityManager em = current.get();
        if (em == null) {
            throw new IllegalStateException("Phải truy cập CSDL bên trong inTransaction");
        }
        return em;
    }

    // Thành công thì commit, lỗi thì rollback.
    // Nếu đang ở trong một transaction khác thì dùng chung, không mở transaction mới
    public <T> T inTransaction(Supplier<T> work) {
        if (current.get() != null) {
            return work.get();
        }
        EntityManager em = factory.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        current.set(em);
        try {
            tx.begin();
            T result = work.get();
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            current.remove();
            em.close();
        }
    }

    public void runInTransaction(Runnable work) {
        inTransaction(() -> {
            work.run();
            return null;
        });
    }

    public void shutdown() {
        factory.close();
    }
}
