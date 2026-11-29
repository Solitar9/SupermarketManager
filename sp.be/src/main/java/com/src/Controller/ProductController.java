package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Service.Interface.ProductService;

public class ProductController extends BaseController {
    public ProductController(ProductService productService, AuthFilter authFilter)
    {
        super("/product", authFilter);
        get("/{id}", true, exchange -> productService.findById(pathParamLong(exchange, "id")));
    }

}
