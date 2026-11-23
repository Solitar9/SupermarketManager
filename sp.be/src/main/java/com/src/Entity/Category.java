package com.src.Entity;

import com.src.Entity.Base.BaseEntity;
import com.src.Shared.Constant.DbSchemas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories", schema = DbSchemas.CATALOG)

//Class danh mục các mặt hàng
public class Category extends BaseEntity { //Class này kế thừa BaseEntity
    @Column(nullable = false, unique = true, length = 100)
    private String name; //tên danh mục hàng
<<<<<<< HEAD:sp.be/src/main/java/com/src/Entity/Categories.java
    
    @Column(length = 1000)
=======

    @Column(length = 255)
>>>>>>> origin/main:sp.be/src/main/java/com/src/Entity/Category.java
    private String description; //mô tả cho danh mục

    public String getName(){ //lấy tên danh mục
        return name;
    }

    public void setName(String name) { //tạo tên cho danh mục hàng mới(hoặc thay đổi tên danh mục hàng cũ)
        this.name = name;
    }

    public String getDescription() {  //lấy mô tả của danh mục hàng
        return description;
    }

    public void setDescription(String description) { //Tạo mô tả cho danh mục hàng
        this.description = description;
    }
}
