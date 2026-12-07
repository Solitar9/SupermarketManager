package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.*;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Shared.Image.ImageDecoder;
import com.src.External.Storage.Interface.StorageService;
import com.src.Shared.Constant.AppConstants;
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
    // Đã thêm: kho lưu file, chỉ biết interface nên không phụ thuộc MinIO
    private final StorageService storageService;

    public ProductServiceImpl(SpDbContext db, ProductRepository productRepository, ProductImageRepository productImageRepository, CategoryRepository categoryRepository, StorageService storageService, ImportReceiptItemRepository importReceiptItemRepository, OrderItemRepository orderItemRepository, StockAdjustmentRepository stockAdjustmentRepository) {
        super(db);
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

            BaseResponsePagingDto<GetProductResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(products.stream().map(p -> {
                GetProductResponseDto response = mapper.map(p, GetProductResponseDto.class);
                response.setCategoryId(p.getCategory().getId());
                response.setCategoryName(p.getCategory().getName());
                response.setThumbnailObjectKey(thumbnails.get(p.getId()));
                return response;
            }).toList());
            result.setTotalItems((int) productRepository.countPaging(dto));
            return result;
        });
    }
    //Service tạo sản phẩm
    @Override
    public CreateProductResponseDto createProduct(CreateProductRequestDto dto) {
        // Đã thêm: chuyển phần kiểm tra null lên đầu, nếu để sau thì dto.getName() gây lỗi 500 trước khi kịp kiểm tra
        if(dto == null || dto.getCode() == null || dto.getName() == null || dto.getPrice() == null || dto.getCategoryId() == null || dto.getUnit() == null) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Chưa điền đầy đủ thông tin cần thiết");
        }
        logger.info("createProduct, name = " + dto.getName() + " code = " +
                dto.getCode() + " category = " + dto.getCategoryId() + " price = " + dto.getPrice() + " unit = " + dto.getUnit() + " stockQuantity = 0 active = true");

        //Dữ liệu chuẩn hóa
        String name = dto.getName().trim();
        String code = dto.getCode().trim();

        // Đã thêm: kiểm tra và giải mã toàn bộ ảnh trước, có ảnh sai thì dừng ngay, chưa ghi gì cả
        List<FileRequest> files = ImageDecoder.decode(dto.getImages());
        if (files.size() > AppConstants.MAX_IMAGES_PER_PRODUCT) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mỗi mặt hàng tối đa " + AppConstants.MAX_IMAGES_PER_PRODUCT + " ảnh");
        }

        // Đã thêm: ghi lại các file đã tải lên để dọn nếu lưu CSDL thất bại
        List<String> uploadedKeys = new ArrayList<>();
        Product saved;
        try {
            saved = db.inTransaction(() -> {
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
                Product created = productRepository.save(product);

                // Đã thêm: tải ảnh lên, ảnh đầu tiên có sortOrder = 1
                uploadImages(created, files, 1, uploadedKeys);
                return created;
            });
        } catch (RuntimeException e) {
            // Đã thêm: CSDL đã rollback thì xoá luôn file vừa tải lên, tránh file rác
            storageService.deleteAll(uploadedKeys);
            throw e;
        }
        logger.info("saved" + saved.getCategory().getId());

        CreateProductResponseDto res = mapper.map(saved, CreateProductResponseDto.class);
        Long categoryId = saved.getCategory().getId();
        res.setCategoryId(categoryId);
        // Đã thêm: trả kèm ảnh và link xem
        res.setImages(findImages(saved.getId()));
        return res;

    }

    //Service sửa thông tin sản phẩm
    @Override
    public UpdateProductResponseDto updateProduct(Long id, UpdateProductRequestDto dto) {
        // Đã thêm: kiểm tra null lên đầu, tránh lỗi 500 khi thiếu dữ liệu
        if(dto == null || dto.getName() == null || dto.getPrice() == null || dto.getUnit() == null || dto.getCategoryId() == null) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Chưa điền đầy đủ thông tin cần thiết");
        }
        logger.info("updateProduct, name = " + dto.getName() + " price = " + dto.getPrice() + " unit = " + dto.getUnit() +
                " category = " + dto.getCategoryId() + " active = " + dto.getActive() + " deletedImageIds = " + dto.getDeletedImageIds());

        String name = dto.getName().trim();
        if(name.length() > 100) {
            throw new UserFriendlyException(ErrorCodes.MAX_NAME_LENGTH, "Tên sản phẩm không được dài quá 100 kí tự");
        }

        // Đã thêm: chuẩn bị ảnh mới, danh sách id cần xoá và 2 danh sách key để dọn file
        List<FileRequest> files = ImageDecoder.decode(dto.getImages());
        Set<Long> deletedIds = dto.getDeletedImageIds() == null ? Set.of() : new HashSet<>(dto.getDeletedImageIds());
        List<String> uploadedKeys = new ArrayList<>();
        List<String> deletedKeys = new ArrayList<>();

        Product updated;
        try {
            updated = db.inTransaction(() -> {
                Product product = productRepository.findById(id).orElseThrow(() ->
                    new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy sản phẩm"));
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

                // Đã thêm: ảnh cần xoá phải thuộc mặt hàng này, tổng số ảnh sau khi sửa không vượt giới hạn
                List<ProductImage> images = productImageRepository.findByProductId(id);
                List<ProductImage> removed = images.stream().filter(image -> deletedIds.contains(image.getId())).toList();
                if (removed.size() != deletedIds.size()) {
                    throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Ảnh cần xoá không thuộc mặt hàng này");
                }
                if (images.size() - removed.size() + files.size() > AppConstants.MAX_IMAGES_PER_PRODUCT) {
                    throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mỗi mặt hàng tối đa " + AppConstants.MAX_IMAGES_PER_PRODUCT + " ảnh");
                }
                for (ProductImage image : removed) {
                    productImageRepository.delete(image);
                    deletedKeys.add(image.getObjectKey());
                }

                // Đã thêm: ảnh mới xếp sau ảnh lớn nhất còn lại
                int nextSortOrder = images.stream()
                        .filter(image -> !deletedIds.contains(image.getId()))
                        .mapToInt(ProductImage::getSortOrder)
                        .max()
                        .orElse(0) + 1;
                uploadImages(product, files, nextSortOrder, uploadedKeys);
                return productRepository.save(product);
            });
        } catch (RuntimeException e) {
            // Đã thêm: lưu thất bại thì xoá file vừa tải lên
            storageService.deleteAll(uploadedKeys);
            throw e;
        }
        // Đã thêm: chỉ xoá file cũ sau khi CSDL đã lưu thành công, tránh mất ảnh khi rollback
        storageService.deleteAll(deletedKeys);

        UpdateProductResponseDto res = mapper.map(updated, UpdateProductResponseDto.class);
        Long categoryId = updated.getCategory().getId();
        res.setCategoryId(categoryId);
        // Đã thêm: trả kèm danh sách ảnh sau khi sửa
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
            // Đã thêm: dùng chung findImages để ảnh trả về có link xem
            response.setImages(findImages(id));
            return response;
        });
    }

    // Đã thêm: lấy ảnh của mặt hàng theo thứ tự hiển thị, kèm link xem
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

    // Đã thêm: lấy 1 ảnh theo id, ảnh của mặt hàng khác thì coi như không tìm thấy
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

    // Đã thêm: đổi entity ảnh sang DTO kèm link xem
    protected ProductImageResponseDto toImageResponse(ProductImage image) {
        ProductImageResponseDto response = mapper.map(image, ProductImageResponseDto.class);
        response.setUrl(storageService.getUrl(image.getObjectKey()));
        return response;
    }

    // Đã thêm: tải ảnh lên thư mục theo mã mặt hàng và lưu key vào CSDL, gọi bên trong transaction.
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
        db.runInTransaction(() -> {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy sản phẩm"));
            if(importReceiptItemRepository.isProductIdExist(product) || orderItemRepository.isProductExistInOrder(product) || stockAdjustmentRepository.isStockAdjusmentBelongToProduct(product)) {
                product.setActive(false);
            } else {
                productRepository.deleteById(id);
            }
        });
    }
}
