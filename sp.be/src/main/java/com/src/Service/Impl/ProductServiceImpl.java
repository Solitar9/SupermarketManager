package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Dto.Response.Product.GetProductResponseDto;
import com.src.Entity.Product;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ProductService;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;

import java.util.List;
import java.util.Map;

public class ProductServiceImpl extends BaseService implements ProductService {

    private static final int DEFAULT_PAGE_NUMBER = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private final ProductRepository productRepository;

    public ProductServiceImpl(SpDbContext db, ProductRepository productRepository) {
        super(db);
        this.productRepository = productRepository;
    }

    // Lấy danh sách mặt hàng: chuẩn hóa tham số phân trang -> truy vấn danh sách + tổng số -> gắn ảnh đại diện
    @Override
    public BaseResponsePagingDto<GetProductResponseDto> findPaging(GetPagingProductRequestDto request) {
        GetPagingProductRequestDto dto = normalizePaging(request);
        logger.info("findPaging, pageNumber=" + dto.getPageNumber()
                + ", pageSize=" + dto.getPageSize()
                + ", keyword=" + dto.getKeyword()
                + ", categoryId=" + dto.getCategoryId()
                + ", active=" + dto.getActive());
        return db.inTransaction(() -> {
            List<Product> products = productRepository.findPaging(dto);
            List<Long> productIds = products.stream().map(Product::getId).toList();
            Map<Long, String> thumbnails = productRepository.findThumbnailKeys(productIds);
            BaseResponsePagingDto<GetProductResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(products.stream()
                    .map(p -> toResponse(p, thumbnails.get(p.getId())))
                    .toList());
            result.setTotalItems((int) productRepository.countPaging(dto));
            return result;
        });
    }

    private GetPagingProductRequestDto normalizePaging(GetPagingProductRequestDto request) {
        GetPagingProductRequestDto dto = request != null ? request : new GetPagingProductRequestDto();
        if (dto.getPageNumber() < DEFAULT_PAGE_NUMBER) {
            dto.setPageNumber(DEFAULT_PAGE_NUMBER);
        }
        if (dto.getPageSize() == 0 || dto.getPageSize() < PagingExtension.DEFAULT_PAGE_SIZE) {
            dto.setPageSize(DEFAULT_PAGE_SIZE);
        }
        return dto;
    }

    private GetProductResponseDto toResponse(Product product, String thumbnailObjectKey) {
        GetProductResponseDto response = mapper.map(product, GetProductResponseDto.class);
        response.setCategoryId(product.getCategory().getId());
        response.setCategoryName(product.getCategory().getName());
        response.setThumbnailObjectKey(thumbnailObjectKey);
        return response;
    }
}
