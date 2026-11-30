package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.ProductImageRepository;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.Dto.Response.Product.GetProductDetailResponseDto;
import com.src.Dto.Response.Product.ProductImageResponseDto;
import com.src.Entity.Product;
import com.src.Entity.ProductImage;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ProductService;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.util.List;

public class ProductServiceImpl extends BaseService implements ProductService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;

    public ProductServiceImpl(
            SpDbContext db,
            ProductRepository productRepository,
            ProductImageRepository productImageRepository) {
        super(db);
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
    }

    @Override
    public GetProductDetailResponseDto findById(Long id) {
        logger.info("findById, id=" + id);

        if (id == null || id <= 0) {
            throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng");
        }

        return db.inTransaction(() -> {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng"));

            List<ProductImage> images = productImageRepository.findByProductId(id);

            GetProductDetailResponseDto response = mapper.map(product, GetProductDetailResponseDto.class);
            if (product.getCategory() != null) {
                response.setCategoryId(product.getCategory().getId());
            }
            response.setImages(
                    images.stream()
                            .map(img -> mapper.map(img, ProductImageResponseDto.class))
                            .toList()
            );
            return response;
        });
    }
}