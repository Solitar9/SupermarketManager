package com.src.Controller;

import com.src.Dto.Request.Product.UpdateProductDiscountRequestDto;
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

        // POST /api/products: thêm mặt hàng kèm ảnh
        post("", true, CreateProductRequestDto.class,
                exchange -> productService.createProduct(readBody(exchange, CreateProductRequestDto.class)));

        // PUT /api/products/{id}: sửa thông tin mặt hàng
        put("/{id}", true, UpdateProductRequestDto.class,
                exchange -> productService.updateProduct(
                        pathParamLong(exchange, "id"),
                        readBody(exchange, UpdateProductRequestDto.class)));
        // GET /api/products/{id}: chi tiết mặt hàng kèm ảnh
        get("/{id}", true, exchange -> productService.findById(pathParamLong(exchange, "id")));

        // GET /api/products/{id}/images: lấy danh sách ảnh của mặt hàng kèm link xem
        get("/{id}/images", true, exchange -> productService.findImages(pathParamLong(exchange, "id")));

        // GET /api/products/{id}/images/{imageId}: lấy 1 ảnh của mặt hàng kèm link xem
        get("/{id}/images/{imageId}", true, exchange -> productService.findImage(
                pathParamLong(exchange, "id"),
                pathParamLong(exchange, "imageId")));

        // PUT /api/products/{id}/discount: đặt phần trăm giảm giá đã duyệt
        put("/{id}/discount", true, UpdateProductDiscountRequestDto.class,
                exchange -> productService.updateDiscount(pathParamLong(exchange, "id"), readBody(exchange, UpdateProductDiscountRequestDto.class)));

        // DELETE /api/products/{id}: có chứng từ thì ngừng kinh doanh, chưa có thì xoá hẳn kèm ảnh
        delete("/{id}", true, exchange -> {
            productService.deleteProduct(pathParamLong(exchange, "id"));
            return null;
        });


    }
}
