package com.src.DbContext.Repository.Base;

import jakarta.persistence.LockModeType;
import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.Entity.Base.BaseEntity;
import java.util.Optional;

// Lớp cha của mọi repository: các thao tác CRUD dùng chung.
// Mọi hàm phải được gọi bên trong db.inTransaction(...) ở tầng service
public abstract class BaseRepository<T extends BaseEntity> {

    protected final SpDbContext db;
    private final Class<T> entityClass;

    protected BaseRepository(SpDbContext db, Class<T> entityClass) {
        this.db = db;
        this.entityClass = entityClass;
    }

    // Tìm theo id, không thấy thì trả về Optional rỗng
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(db.entityManager().find(entityClass, id));
    }

    // Tìm theo id và khoá dòng tới hết transaction. Đọc lại từ CSDL để không dùng số liệu cũ trong bộ nhớ
    public Optional<T> findByIdForUpdate(Long id) {
        Optional<T> entity = findById(id);
        entity.ifPresent(found -> db.entityManager().refresh(found, LockModeType.PESSIMISTIC_WRITE));
        return entity;
    }

    // Thêm mới nếu chưa có id, ngược lại cập nhật bản ghi đã có
    public T save(T entity) {
        if (entity.isNew()) {
            db.entityManager().persist(entity);
            return entity;
        }
        return db.entityManager().merge(entity);
    }
}
