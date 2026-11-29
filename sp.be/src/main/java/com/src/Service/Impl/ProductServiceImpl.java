package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ProductService;

public class ProductServiceImpl extends BaseService implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(SpDbContext db, ProductServiceImpl productRepository) {
        super(db);
        this.productRepository = productRepository;
    }
    
}
