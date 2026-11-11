package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.User;
import java.util.Optional;

public class UserRepository extends BaseRepository<User> {

    public UserRepository(SpDbContext db) {
        super(db, User.class);
    }

    // Tìm user theo tên đăng nhập, dùng khi đăng nhập và khi seed admin
    public Optional<User> findByUsername(String username) {
        // JPQL viết theo tên class/field Java (User, username), không phải tên bảng/cột
        return db.entityManager()
                .createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }
}
