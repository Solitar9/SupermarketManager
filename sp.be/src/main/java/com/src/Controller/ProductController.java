package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Service.Interface.ProductService;

//Các API quản lý mặt hàng, đường dẫn gốc /api/products
public class ProductController extends BaseController {

    public ProductController(ProductService productService, AuthFilter authFilter) {
        super("/products", authFilter);
        // GET /api/products: lấy danh sách mặt hàng có phân trang, tìm theo mã/tên, lọc theo danh mục và trạng thái
        get("", true, GetPagingProductRequestDto.class,
                exchange -> productService.findPaging(readQuery(exchange, GetPagingProductRequestDto.class)));
    }
}
