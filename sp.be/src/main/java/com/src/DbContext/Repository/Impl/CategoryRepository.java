package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.Category;

import java.util.Optional;

public class CategoryRepository extends BaseRepository<Category> {
    public CategoryRepository(SpDbContext db){
        super(db,Category.class);
    }
    //Kiểm tra tên đã có danh mục khác dùng hay chưa , id là id đang create or update
    public boolean existsByName(String name, Long id){
        return db.entityManager().createQuery("SELECT COUNT(c) FROM Category c WHERE LOWER(c.name) = LOWER(:name) AND c.id <> :id", Long.class)
                .setParameter("name", name)
                .setParameter("id", id)
                .getSingleResult() > 0;



    }
}
