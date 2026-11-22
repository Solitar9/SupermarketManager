package com.src.Entity.Base;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import com.src.Entity.User;

// Lớp cha của mọi entity: id tự tăng và thời gian tạo/sửa.
// @MappedSuperclass: không tạo bảng riêng, các cột này nằm trong bảng của lớp con
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(name = "created_at", nullable = false, updatable = false)
    protected LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    protected LocalDateTime updatedAt;


    //Người tạo bản ghi(người tạo hóa đơn, người điều chỉnh,...)
    //Cho phép null(vì bảng User kế thừa BaseEntity, lúc đầu bảng User chưa có người tạo
    //Không cascade(xóa user thì không được xóa những hóa đơn hay giấy tờ mà người này làm
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    protected User createdBy;

    // Hibernate tự gọi trước khi INSERT
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    // Hibernate tự gọi trước khi UPDATE
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Chưa có id nghĩa là chưa được lưu xuống DB
    public boolean isNew() {
        return id == null;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
}
