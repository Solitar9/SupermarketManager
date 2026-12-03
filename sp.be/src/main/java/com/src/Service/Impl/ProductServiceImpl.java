package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.CategoryRepository;
import com.src.DbContext.Repository.Impl.ProductImageRepository;
import com.src.DbContext.Repository.Impl.ProductRepository;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Dto.Response.Product.*;
import com.src.Entity.Category;
import com.src.Entity.Product;
import com.src.Entity.ProductImage;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ProductService;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import java.util.List;
import java.util.Map;
import com.src.Dto.Request.Product.CreateProductRequestDto;
import com.src.Dto.Request.Product.UpdateProductRequestDto;
import com.src.Dto.Response.Product.GetProductDetailResponseDto;
import com.src.Dto.Response.Product.GetProductResponseDto;
import com.src.Dto.Response.Product.ProductImageResponseDto;
import com.src.Exception.UserFriendlyException;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.math.BigDecimal;


public class ProductServiceImpl extends BaseService implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    private static final int DEFAULT_PAGE_NUMBER = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private final ProductImageRepository productImageRepository;

    public ProductServiceImpl(SpDbContext db, ProductRepository productRepository, ProductImageRepository productImageRepository, CategoryRepository categoryRepository) {
        super(db);
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.categoryRepository = categoryRepository;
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
    //Service tạo sản phẩm
    @Override
    public CreateProductResponseDto createProduct(CreateProductRequestDto dto) {
        logger.info("createProduct, name = " + (dto == null ? null : dto.getName()) + " code = " +
                dto.getCode() + " category = " + dto.getCategoryId() + " price = " + dto.getPrice() + " unit = " + dto.getUnit() + " stockQuantity = 0 active = true");

        //Dữ liệu chuẩn hóa
        String name = dto.getName().trim();
        String code = dto.getCode().trim();
        //Kiểm tra dữ liệu null
        if(dto == null || dto.getCode() == null || dto.getName() == null || dto.getPrice() == null || dto.getCategoryId() == null || dto.getUnit() == null) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Chưa điền đầy đủ thông tin cần thiết");
        }

        Product saved = db.inTransaction(() -> {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));

            if(productRepository.productExistByCode(code, null) == true) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mã định danh không được trùng");
            }
            if(productRepository.productExistByName(name, null)) {
                throw new UserFriendlyException(ErrorCodes.SAME_NAME, "Tên sản phẩm bị trùng với sản phẩm khác");
            }
            if(dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Giá mặt hàng không được phép nhỏ hơn 0");
            }
            Product product = new Product();
            product.setName(name);
            product.setCategory(category);
            product.setPrice(dto.getPrice());
            product.setCode(code);
            product.setUnit(dto.getUnit());
            return productRepository.save(product);
        });
        logger.info("saved" + saved.getCategory().getId());

        CreateProductResponseDto res = mapper.map(saved, CreateProductResponseDto.class);
        Long categoryId = saved.getCategory().getId();
        res.setCategoryId(categoryId);
        return res;

    }

    //Service sửa thông tin sản phẩm
    @Override
    public UpdateProductResponseDto updateProduct(Long id, UpdateProductRequestDto dto) {
        logger.info("updateProduct, name = " + dto.getName() + " price = " + dto.getPrice() + " unit = " + dto.getUnit() +
                " category = " + dto.getCategoryId() + " active = " + dto.getActive());

        String name = dto.getName().trim();
        if(name.length() > 100) {
            throw new UserFriendlyException(ErrorCodes.MAX_NAME_LENGTH, "Tên sản phẩm không được dài quá 100 kí tự");
        }

        Product updated = db.inTransaction(() -> {
            Product product = productRepository.findById(id).orElseThrow(() ->
                new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy sản phẩm"));
            if(dto == null) {
                throw new UserFriendlyException(ErrorCodes.NO_REQUEST, "Không có thông tin nào để sửa");
            }

            if(productRepository.productExistByName(name, id)) {
                throw new UserFriendlyException(ErrorCodes.SAME_NAME, "Tên sản phẩm bị trùng với sản phẩm khác");
            }

            if(dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new UserFriendlyException(ErrorCodes.UNABLE_TO_UNDER_0, "Giá sản phẩm không được nhỏ hơn  0");
            }
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));

            product.setName(name);
            product.setUnit(dto.getUnit());
            product.setPrice(dto.getPrice());
            product.setCategory(category);
            product.setActive(dto.getActive());
            return productRepository.save(product);
        });

        UpdateProductResponseDto res = mapper.map(updated, UpdateProductResponseDto.class);
        Long categoryId = updated.getCategory().getId();
        res.setCategoryId(categoryId);
        return res;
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

    //Service xóa mặt hàng
    @Override
    public void deleteProduct (Long id) {
        logger.info("delete, id =" + id);
        db.runInTransaction(() -> {
            if(productRepository.findById(id).isEmpty()) {
                throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy sản phẩm cần xóa");
            }
            if(productRepository.existedProductInStock(id)) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mặt hàng muốn xóa vẫn còn tồn kho");
            }
            if(productRepository.productIsActive(id)) {
                throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mặt hàng muốn xóa vẫn đang kinh doanh");
            }
            productRepository.deleteById(id);
        });
    }
}
