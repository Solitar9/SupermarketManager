package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.Product;
import jakarta.persistence.TypedQuery;

public class ProductRepository extends BaseRepository<Product> {

    public ProductRepository(SpDbContext db) {
        super(db, Product.class);
    }

    //Truy vấn kiểm tra mã định danh sản phẩm có trùng hay không
    public boolean productExistByCode(String code, Long id) {
        String jpql = "SELECT COUNT(p) FROM Product p WHERE p.code = :code"
                + (id != null ? " AND p.id <> :id" : "");
        TypedQuery<Long> query = db.entityManager().createQuery(jpql, Long.class)
                .setParameter("code", code);
        if(id != null) {
            query.setParameter("id", id);
        }
        return query.getSingleResult() > 0;
    }

    //Kiểm tra danh mục có tồn tại hay không thì sử dụng findById() trong BaseRepository

    //Truy vấn kiểm tra tên sản phẩm có trùng hay không
    public boolean productExistByName(String name, Long id) {
        String jpql = "SELECT COUNT(p) FROM Product p WHERE p.name = :name"
                + (id != null ? " AND p.id <> :id" : "");
        TypedQuery<Long> query = db.entityManager().createQuery(jpql, Long.class)
                .setParameter("name", name);
        if(id != null) {
            query.setParameter("id", id);
        }
        return query.getSingleResult() > 0;
    }


}
