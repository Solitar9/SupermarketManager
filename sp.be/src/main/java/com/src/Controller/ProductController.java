package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Service.Interface.ProductService;

public class ProductController extends BaseController {
    public ProductController(ProductService productService, AuthFilter authFilter)
    {
        super("/product", authFilter);
        get("/{id}", true, exchange -> productService.findById(pathParamLong(exchange, "id")));
      
        //Thêm sản phẩm
        post("", true, CreateProductRequestDto.class,
                exchange -> productService.createProduct(readBody(exchange, CreateProductRequestDto.class)));

        //Put, sửa thông tin sản phẩm
        put("/{id}", true, UpdateProductRequestDto.class,
                exchange -> productService.updateProduct(
                        pathParamLong(exchange, "id"),
                        readBody(exchange, UpdateProductRequestDto.class)));
    }

}
