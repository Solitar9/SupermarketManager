package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Product.CreateProductRequestDto;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Dto.Request.Product.UpdateProductRequestDto;
import com.src.Dto.Response.Product.UpdateProductResponseDto;
import com.src.Service.Interface.ProductService;

//Các API quản lý mặt hàng, đường dẫn gốc /api/products
public class ProductController extends BaseController {

    public ProductController(ProductService productService, AuthFilter authFilter) {
        super("/products", authFilter);
        // GET /api/products: lấy danh sách mặt hàng có phân trang, tìm theo mã/tên, lọc theo danh mục và trạng thái
        get("", true, GetPagingProductRequestDto.class,
                exchange -> productService.findPaging(readQuery(exchange, GetPagingProductRequestDto.class)));

        //Thêm sản phẩm
        post("", true, CreateProductRequestDto.class,
                exchange -> productService.createProduct(readBody(exchange, CreateProductRequestDto.class)));

        //Put, sửa thông tin sản phẩm
        put("/{id}", true, UpdateProductRequestDto.class,
                exchange -> productService.updateProduct(
                        pathParamLong(exchange, "id"),
                        readBody(exchange, UpdateProductRequestDto.class)));
        get("/{id}", true, exchange -> productService.findById(pathParamLong(exchange, "id")));

        // Đã thêm: GET /api/products/{id}/images: lấy danh sách ảnh của mặt hàng kèm link xem
        get("/{id}/images", true, exchange -> productService.findImages(pathParamLong(exchange, "id")));

        // Đã thêm: GET /api/products/{id}/images/{imageId}: lấy 1 ảnh của mặt hàng kèm link xem
        get("/{id}/images/{imageId}", true, exchange -> productService.findImage(
                pathParamLong(exchange, "id"),
                pathParamLong(exchange, "imageId")));

        //Delete, xóa mặt hàng( xóa cứng khỏi database, nhưng không xóa các dòng phiếu nhập và hóa đơn liên quan)
        delete("/{id}", true, exchange -> {
            productService.deleteProduct(pathParamLong(exchange, "id"));
            return null;
        });


    }
}
