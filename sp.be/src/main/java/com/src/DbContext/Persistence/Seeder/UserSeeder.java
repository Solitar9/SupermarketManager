package com.src.DbContext.Persistence.Seeder;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.UserRepository;
import com.src.Entity.User;
import com.src.Util.PasswordHasher;

// Tạo tài khoản admin mặc định nếu chưa có, để có tài khoản đăng nhập lần đầu
public class UserSeeder {

    private static final String ADMIN_FULL_NAME = "Quản trị viên";

    private final SpDbContext db;
    private final UserRepository userRepository;

    public UserSeeder(SpDbContext db, UserRepository userRepository) {
        this.db = db;
        this.userRepository = userRepository;
    }

    // Đã có user trùng username thì bỏ qua, chưa có thì tạo mới với mật khẩu đã băm
    public void seed(String username, String password) {
        db.runInTransaction(() -> {
            if (userRepository.findByUsername(username).isPresent()) {
                return;
            }
            User admin = new User();
            admin.setUsername(username);
            admin.setPasswordHash(PasswordHasher.hash(password));
            admin.setFullName(ADMIN_FULL_NAME);
            userRepository.save(admin);
        });
    }
}
