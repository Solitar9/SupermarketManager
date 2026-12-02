package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Product.CreateProductRequestDto;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Dto.Request.Product.UpdateProductRequestDto;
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
         // GET /api/products: lấy danh sách mặt hàng có phân trang, tìm theo mã/tên, lọc theo danh mục và trạng thái
        get("", true, GetPagingProductRequestDto.class,
                exchange -> productService.findPaging(readQuery(exchange, GetPagingProductRequestDto.class)));
    }

}
