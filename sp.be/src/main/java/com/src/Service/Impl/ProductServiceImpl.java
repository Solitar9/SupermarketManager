package com.src.Service.Impl;

import com.src.Dto.Request.Product.UpdateProductDiscountRequestDto;
import com.src.Shared.Price.PriceCalculator;
import java.time.LocalDate;
import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.*;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Shared.Image.ImageDecoder;
import com.src.External.Storage.Interface.StorageService;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.Constant.ProductTag;
import com.src.Shared.HttpRequest.File.FileRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import com.src.Dto.Response.Product.*;
import com.src.Entity.Category;
import com.src.Entity.Product;
import com.src.Entity.ProductImage;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.ProductService;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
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
    private final ProductImageRepository productImageRepository;
    private final ImportReceiptItemRepository importReceiptItemRepository;
    private final OrderItemRepository orderItemRepository;
    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final StockLotRepository stockLotRepository;
    // Kho lưu file, chỉ biết interface nên không phụ thuộc MinIO
    private final StorageService storageService;

    public ProductServiceImpl(SpDbContext db, ProductRepository productRepository, ProductImageRepository productImageRepository, CategoryRepository categoryRepository, StorageService storageService, ImportReceiptItemRepository importReceiptItemRepository, OrderItemRepository orderItemRepository, StockAdjustmentRepository stockAdjustmentRepository, StockLotRepository stockLotRepository) {
        super(db);
        this.stockLotRepository = stockLotRepository;
        this.storageService = storageService;
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.categoryRepository = categoryRepository;
        this.importReceiptItemRepository = importReceiptItemRepository;
        this.orderItemRepository = orderItemRepository;
        this.stockAdjustmentRepository = stockAdjustmentRepository;
    }

    // Lấy danh sách mặt hàng: truy vấn danh sách + tổng số -> gắn ảnh đại diện
    @Override
    public BaseResponsePagingDto<GetProductResponseDto> findPaging(GetPagingProductRequestDto dto) {
        logger.info("findPaging, pageNumber=" + dto.getPageNumber()
                + ", pageSize=" + dto.getPageSize()
                + ", keyword=" + dto.getKeyword()
                + ", categoryId=" + dto.getCategoryId()
                + ", active=" + dto.getActive());

        return db.inTransaction(() -> {
            List<Product> products = productRepository.findPaging(dto);
            Map<Long, String> thumbnails = productImageRepository.findThumbnailKeys(
                    products.stream().map(Product::getId).toList());

            Map<Long, LocalDate> expiryDates = stockLotRepository.findNearestExpiry(products.stream().map(Product::getId).toList());

            BaseResponsePagingDto<GetProductResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(products.stream().map(p -> {
                GetProductResponseDto response = mapper.map(p, GetProductResponseDto.class);
                response.setCategoryId(p.getCategory().getId());
                response.setCategoryName(p.getCategory().getName());
                response.setTags(p.getTagNames());
                response.setSalePrice(PriceCalculator.salePrice(p.getPrice(), p.getDiscountPercent()));
                response.setNearestExpiry(expiryDates.get(p.getId()));
                String thumbnailKey = thumbnails.get(p.getId());
                response.setThumbnailObjectKey(thumbnailKey);
                if (thumbnailKey != null) {
                    response.setThumbnailUrl(storageService.getUrl(thumbnailKey));
                }
                return response;
            }).toList());
            result.setTotalItems((int) productRepository.countPaging(dto));
            return result;
        });
    }
    //Service tạo sản phẩm
    @Override
    public CreateProductResponseDto createProduct(CreateProductRequestDto dto) {
        // Kiểm tra dữ liệu bắt buộc và độ dài trước, sai thì báo 400
        if(dto == null || isBlank(dto.getCode()) || isBlank(dto.getName()) || dto.getPrice() == null || dto.getCategoryId() == null || isBlank(dto.getUnit())) {
            throw new UserFriendlyException(ErrorCodes.PRODUCT_FIELDS_REQUIRED);
        }
        // Giới hạn khớp với độ dài cột trong entity Product
        if (dto.getCode().trim().length() > 50 || dto.getName().trim().length() > 200 || dto.getUnit().trim().length() > 20) {
            throw new UserFriendlyException(ErrorCodes.PRODUCT_FIELDS_TOO_LONG);
        }
        logger.info("createProduct, name = " + dto.getName() + " code = " +
                dto.getCode() + " category = " + dto.getCategoryId() + " price = " + dto.getPrice() + " unit = " + dto.getUnit() + " stockQuantity = 0 active = true");

        //Dữ liệu chuẩn hóa
        String name = dto.getName().trim();
        String code = dto.getCode().trim();

        // Kiểm tra và giải mã toàn bộ ảnh trước, có ảnh sai thì dừng ngay, chưa ghi gì cả
        List<FileRequest> files = ImageDecoder.decode(dto.getImages());
        if (files.size() > AppConstants.MAX_IMAGES_PER_PRODUCT) {
            throw new UserFriendlyException(ErrorCodes.PRODUCT_TOO_MANY_IMAGES);
        }

        // Ghi lại các file đã tải lên để dọn nếu lưu CSDL thất bại
        List<String> uploadedKeys = new ArrayList<>();
        Product saved;
        try {
            saved = db.inTransaction(() -> {
                Category category = categoryRepository.findById(dto.getCategoryId())
                        .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));

                if(productRepository.productExistByCode(code, null) == true) {
                    throw new UserFriendlyException(ErrorCodes.PRODUCT_CODE_EXISTED);
                }
                if(dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new UserFriendlyException(ErrorCodes.PRODUCT_PRICE_INVALID);
                }
                Product product = new Product();
                product.setName(name);
                product.setCategory(category);
                product.setPrice(dto.getPrice());
                product.setCode(code);
                product.setUnit(dto.getUnit().trim());
                product.replaceTags(ProductTag.parseAll(dto.getTags()));
                Product created = productRepository.save(product);

                // Tải ảnh lên, ảnh đầu tiên có sortOrder = 1
                uploadImages(created, files, 1, uploadedKeys);
                return created;
            });
        } catch (RuntimeException e) {
            // CSDL đã rollback thì xoá luôn file vừa tải lên, tránh file rác
            storageService.deleteAll(uploadedKeys);
            throw e;
        }
        logger.info("saved" + saved.getCategory().getId());

        CreateProductResponseDto res = mapper.map(saved, CreateProductResponseDto.class);
        Long categoryId = saved.getCategory().getId();
        res.setCategoryId(categoryId);
        res.setTags(saved.getTagNames());
        // Trả kèm ảnh và link xem
        res.setImages(findImages(saved.getId()));
        return res;

    }

    //Service sửa thông tin sản phẩm
    @Override
    public UpdateProductResponseDto updateProduct(Long id, UpdateProductRequestDto dto) {
        // Kiểm tra dữ liệu bắt buộc trước, thiếu thì báo 400
        if (dto == null || isBlank(dto.getName()) || dto.getPrice() == null || isBlank(dto.getUnit()) || dto.getCategoryId() == null) {
            throw new UserFriendlyException(ErrorCodes.PRODUCT_FIELDS_REQUIRED);
        }
        if (dto.getName().trim().length() > 200 || dto.getUnit().trim().length() > 20) {
            throw new UserFriendlyException(ErrorCodes.PRODUCT_FIELDS_TOO_LONG);
        }
        if (dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new UserFriendlyException(ErrorCodes.PRODUCT_PRICE_INVALID);
        }
        logger.info("updateProduct, name = " + dto.getName() + " price = " + dto.getPrice() + " unit = " + dto.getUnit() +
                " category = " + dto.getCategoryId() + " active = " + dto.getActive() + " deletedImageIds = " + dto.getDeletedImageIds());

        String name = dto.getName().trim();

        // Chuẩn bị ảnh mới, danh sách id cần xoá và 2 danh sách key để dọn file
        List<FileRequest> files = ImageDecoder.decode(dto.getImages());
        Set<Long> deletedIds = dto.getDeletedImageIds() == null ? Set.of() : new HashSet<>(dto.getDeletedImageIds());
        List<String> uploadedKeys = new ArrayList<>();
        List<String> deletedKeys = new ArrayList<>();

        Product updated;
        try {
            updated = db.inTransaction(() -> {
                Product product = productRepository.findById(id).orElseThrow(() ->
                    new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy sản phẩm"));
                Category category = categoryRepository.findById(dto.getCategoryId())
                        .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));

                product.setName(name);
                product.setUnit(dto.getUnit().trim());
                product.setPrice(dto.getPrice());
                product.setCategory(category);
                if (dto.getActive() != null) {
                    product.setActive(dto.getActive());
                }
                if (dto.getTags() != null) {
                    product.replaceTags(ProductTag.parseAll(dto.getTags()));
                }

                // Ảnh cần xoá phải thuộc mặt hàng này, tổng số ảnh sau khi sửa không vượt giới hạn
                List<ProductImage> images = productImageRepository.findByProductId(id);
                List<ProductImage> removed = images.stream().filter(image -> deletedIds.contains(image.getId())).toList();
                if (removed.size() != deletedIds.size()) {
                    throw new UserFriendlyException(ErrorCodes.PRODUCT_IMAGE_NOT_OWNED);
                }
                if (images.size() - removed.size() + files.size() > AppConstants.MAX_IMAGES_PER_PRODUCT) {
                    throw new UserFriendlyException(ErrorCodes.PRODUCT_TOO_MANY_IMAGES);
                }
                for (ProductImage image : removed) {
                    productImageRepository.delete(image);
                    deletedKeys.add(image.getObjectKey());
                }

                // Ảnh mới xếp sau ảnh lớn nhất còn lại
                int nextSortOrder = images.stream()
                        .filter(image -> !deletedIds.contains(image.getId()))
                        .mapToInt(ProductImage::getSortOrder)
                        .max()
                        .orElse(0) + 1;
                uploadImages(product, files, nextSortOrder, uploadedKeys);
                return productRepository.save(product);
            });
        } catch (RuntimeException e) {
            // Lưu thất bại thì xoá file vừa tải lên
            storageService.deleteAll(uploadedKeys);
            throw e;
        }
        // Chỉ xoá file cũ sau khi CSDL đã lưu thành công, tránh mất ảnh khi rollback
        storageService.deleteAll(deletedKeys);

        UpdateProductResponseDto res = mapper.map(updated, UpdateProductResponseDto.class);
        Long categoryId = updated.getCategory().getId();
        res.setCategoryId(categoryId);
        res.setTags(updated.getTagNames());
        // Trả kèm danh sách ảnh sau khi sửa
        res.setImages(findImages(id));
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

            GetProductDetailResponseDto response = mapper.map(product, GetProductDetailResponseDto.class);
            if (product.getCategory() != null) {
                response.setCategoryId(product.getCategory().getId());
            }
            response.setTags(product.getTagNames());
            response.setSalePrice(PriceCalculator.salePrice(product.getPrice(), product.getDiscountPercent()));
            // Dùng chung findImages để ảnh trả về có link xem
            response.setImages(findImages(id));
            return response;
        });
    }

    // Lấy ảnh của mặt hàng theo thứ tự hiển thị, kèm link xem
    @Override
    public List<ProductImageResponseDto> findImages(Long productId) {
        logger.info("findImages, productId=" + productId);
        return db.inTransaction(() -> {
            if (productRepository.findById(productId).isEmpty()) {
                throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng");
            }
            return productImageRepository.findByProductId(productId).stream()
                    .map(this::toImageResponse)
                    .toList();
        });
    }

    // Lấy 1 ảnh theo id, ảnh của mặt hàng khác thì coi như không tìm thấy
    @Override
    public ProductImageResponseDto findImage(Long productId, Long imageId) {
        logger.info("findImage, productId=" + productId + ", imageId=" + imageId);
        return db.inTransaction(() -> {
            ProductImage image = productImageRepository.findById(imageId)
                    .filter(found -> found.getProduct().getId().equals(productId))
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy ảnh của mặt hàng"));
            return toImageResponse(image);
        });
    }

    // Đổi entity ảnh sang DTO kèm link xem
    protected ProductImageResponseDto toImageResponse(ProductImage image) {
        ProductImageResponseDto response = mapper.map(image, ProductImageResponseDto.class);
        response.setUrl(storageService.getUrl(image.getObjectKey()));
        return response;
    }

    // Tải ảnh lên thư mục theo mã mặt hàng và lưu key vào CSDL, gọi bên trong transaction.
    // uploadedKeys ghi lại file đã tải để nơi gọi dọn nếu transaction thất bại
    protected void uploadImages(Product product, List<FileRequest> files, int firstSortOrder, List<String> uploadedKeys) {
        storageService.uploadAll(AppConstants.PRODUCT_IMAGE_FOLDER + "/" + product.getCode(), files, uploadedKeys);
        for (int i = 0; i < uploadedKeys.size(); i++) {
            ProductImage image = new ProductImage();
            image.setProduct(product);
            image.setObjectKey(uploadedKeys.get(i));
            image.setSortOrder(firstSortOrder + i);
            productImageRepository.save(image);
        }
    }

    //Service xóa mặt hàng
    @Override
    public void deleteProduct (Long id) {
        logger.info("delete, id =" + id);
        List<String> deletedKeys = db.inTransaction(() -> {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng"));
            if (importReceiptItemRepository.existsByProduct(product) || orderItemRepository.existsByProduct(product)
                    || stockAdjustmentRepository.existsByProduct(product)) {
                product.setActive(false);
                return List.<String>of();
            }
            List<String> keys = productImageRepository.findByProductId(id).stream().map(ProductImage::getObjectKey).toList();
            productRepository.deleteById(id);
            return keys;
        });
        // Xoá file sau khi CSDL đã xoá xong
        storageService.deleteAll(deletedKeys);
    }

    // Đặt phần trăm giảm giá đã được chủ tiệm duyệt, 0 là bỏ giảm
    @Override
    public GetProductDetailResponseDto updateDiscount(Long id, UpdateProductDiscountRequestDto dto) {
        if (dto == null || dto.getDiscountPercent() == null || dto.getDiscountPercent() < 0 || dto.getDiscountPercent() > 99) {
            throw new UserFriendlyException(ErrorCodes.PRODUCT_DISCOUNT_INVALID);
        }
        logger.info("updateDiscount, id=" + id + ", discountPercent=" + dto.getDiscountPercent());
        return db.inTransaction(() -> {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy mặt hàng"));
            product.setDiscountPercent(dto.getDiscountPercent());
            return findById(id);
        });
    }
}
