package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import jakarta.persistence.TypedQuery;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Entity.Product;

public class ProductRepository extends BaseRepository<Product>{
    public ProductRepository(SpDbContext db) {
        super(db, Product.class);
    }
}
