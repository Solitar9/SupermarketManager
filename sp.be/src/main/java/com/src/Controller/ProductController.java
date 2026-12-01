package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Product.CreateProductRequestDto;
import com.src.Dto.Request.Product.UpdateProductRequestDto;
import com.src.Dto.Response.Product.UpdateProductResponseDto;
import com.src.Service.Interface.ProductService;

public class ProductController extends BaseController {
    public ProductController(ProductService productService, AuthFilter authFilter) {
        super("/product", authFilter);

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
