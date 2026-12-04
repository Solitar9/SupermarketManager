package com.src.Service.Interface;

import com.src.Dto.Response.Product.ProductImageResponseDto;
import java.util.List;

import com.src.Dto.Request.Category.CreateCategoryRequestDto;
import com.src.Dto.Request.Product.CreateProductRequestDto;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Dto.Request.Product.UpdateProductRequestDto;
import com.src.Dto.Response.Product.CreateProductResponseDto;
import com.src.Dto.Response.Product.GetProductDetailResponseDto;
import com.src.Dto.Response.Product.GetProductResponseDto;
import com.src.Dto.Response.Product.UpdateProductResponseDto;
import com.src.Entity.Product;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;

public interface ProductService {
    public CreateProductResponseDto createProduct(CreateProductRequestDto dto);

    public UpdateProductResponseDto updateProduct(Long id, UpdateProductRequestDto dto);

    public GetProductDetailResponseDto findById(Long id);

    BaseResponsePagingDto<GetProductResponseDto> findPaging(GetPagingProductRequestDto dto);

    public void deleteProduct(Long id);

    // Đã thêm: lấy danh sách ảnh của mặt hàng kèm link xem
    List<ProductImageResponseDto> findImages(Long productId);

    // Đã thêm: lấy 1 ảnh theo id, ảnh phải thuộc đúng mặt hàng
    ProductImageResponseDto findImage(Long productId, Long imageId);

}
