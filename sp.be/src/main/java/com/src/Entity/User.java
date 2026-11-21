package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

// Tài khoản đăng nhập, lưu ở bảng auth.users (hệ thống chỉ có ADMIN)
@Entity
@Table(name = "users", schema = DbSchemas.AUTH) /*schema: định nghĩa cho các bảng có cùng điểm chung
                                                    vd: sales.abc, inventory.abc*/
public class User extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // Chỉ lưu mật khẩu đã băm (PasswordHasher), không bao giờ lưu mật khẩu gốc
    @Column(name = "password", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false)
    private boolean active = true;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
