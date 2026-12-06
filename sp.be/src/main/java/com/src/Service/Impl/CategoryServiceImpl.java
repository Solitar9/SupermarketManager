package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.CategoryRepository;
import com.src.Dto.Request.Category.CreateCategoryRequestDto;
import com.src.Dto.Request.Category.UpdateCategoryRequestDto;
import com.src.Dto.Request.Category.GetPagingCategoryRequestDto;
import com.src.Dto.Response.Category.GetCategoryResponseDto;
import com.src.Dto.Response.Product.ProductImageResponseDto;
import com.src.Entity.Category;
import com.src.Entity.ProductImage;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.CategoryService;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Shared.HttpRequest.Error.ErrorCodes;


import java.util.List;
import java.util.Optional;

// Xử lý nghiệp vụ cho danh mục hàng hóa (CRUD, phân trang và lấy ảnh gián tiếp từ sản phẩm)
public class CategoryServiceImpl extends BaseService implements CategoryService {

    private final CategoryRepository categoryRepository;

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 1000;

    // Khởi tạo service với DB context và repository danh mục
    public CategoryServiceImpl(SpDbContext db, CategoryRepository categoryRepository) {
        super(db);
        this.categoryRepository = categoryRepository;
    }

    // Tạo mới danh mục sau khi chuẩn hóa dữ liệu và kiểm tra trùng tên
    @Override
    public GetCategoryResponseDto create(CreateCategoryRequestDto dto) {
        logger.info("create, name = " + (dto == null ? null : dto.getName()));

        // Dữ liệu đã chuẩn hoá để riêng ra biến, không sửa lại dto đầu vào
        String name = dto.getName().trim();
        String description = isBlank(dto.getDescription()) ? null : dto.getDescription().trim();

        // Kiểm tra giới hạn độ dài tên danh mục
        if (name.length() > MAX_NAME_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.MAX_NAME_LENGTH);
        }

        Category saved = db.inTransaction(() -> {
            // Thêm mới nên chưa có id, truyền null để kiểm tra trùng với mọi danh mục
            if (categoryRepository.existsByName(name, null)) {
                throw new UserFriendlyException(ErrorCodes.FOUND, "Tên danh mục đã tồn tại");
            }

            Category category = new Category();
            category.setName(name);
            category.setDescription(description);
            return categoryRepository.save(category);
        });
        return mapper.map(saved, GetCategoryResponseDto.class);


    }

    // Lấy danh sách danh mục và phân trang
    @Override
    public BaseResponsePagingDto<GetCategoryResponseDto> findPaging(GetPagingCategoryRequestDto dto) {
        logger.info("findPaging, pageSize =" + dto.getPageSize() + ", pageNumber=" + dto.getPageNumber() + ", keyWord=" + dto.getKeyword());

        return db.inTransaction(() -> {
            List<Category> categories = categoryRepository.findPaging(dto);
            BaseResponsePagingDto<GetCategoryResponseDto> result = new BaseResponsePagingDto<>();
            // Ánh xạ danh sách entity sang DTO cho trang hiện tại
            result.setItems(categories.stream().map(category -> mapper.map(category, GetCategoryResponseDto.class)).toList());
            result.setTotalItems((int) categoryRepository.countPaging(dto));
            return result;
        });
    }

    // Chuyển đổi entity ProductImage sang DTO trả về
    private ProductImageResponseDto toImageResponse(ProductImage image) {
        ProductImageResponseDto dto = new ProductImageResponseDto();
        dto.setId(image.getId());
        // Ánh xạ objectKey và thứ tự hiển thị của ảnh
        dto.setObjectKey(image.getObjectKey());
        dto.setSortOrder(image.getSortOrder());
        return dto;
    }

    // Lấy thông tin chi tiết danh mục kèm danh sách ảnh từ các sản phẩm thuộc danh mục
    @Override
    public GetCategoryResponseDto findById(Long id) {
        logger.info("findById, id=" + id);

        // Chặn sớm id không hợp lệ trước khi mở transaction DB
        if (id == null || id <= 0) {
            throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục");
        }

        return db.inTransaction(() -> {
            // Tìm danh mục theo id; báo lỗi nếu không tồn tại
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));

            // Map thông tin danh mục và nạp danh sách ảnh gián tiếp trong cùng transaction
            GetCategoryResponseDto dto = mapper.map(category, GetCategoryResponseDto.class);
            List<ProductImageResponseDto> images = categoryRepository.findImagesByCategoryId(id).stream()
                    .map(this::toImageResponse)
                    .toList();
            dto.setImages(images);

            return dto;
        });
}

    // Xóa danh mục nếu tồn tại và không còn mặt hàng trực thuộc
    @Override
    public void deleteCategory(Long id) {
        logger.info("deleteCategory, id =" + id);
        db.runInTransaction(() -> {
            if (categoryRepository.findById(id).isEmpty()) {
                throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục");
            } else {
                // Không cho phép xóa danh mục đang chứa sản phẩm
                if (categoryRepository.isCategoryUnempty(id)) {
                    throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Không thể xóa danh mục có mặt hàng");
                } else {
                    categoryRepository.deleteCategoryById(id);
                }
            }
        });
    }

    // Sửa danh mục: kiểm tra dữ liệu nhập -> tìm danh mục -> kiểm tra trùng tên với danh mục khác -> lưu.
    @Override
    public GetCategoryResponseDto update(Long id, UpdateCategoryRequestDto dto) {
        logger.info("update category, id = " + id + ", name = " + (dto == null ? null : dto.getName()));

        // Kiểm tra dto null hoặc tên danh mục rỗng
        if (dto == null || isBlank(dto.getName())) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Tên danh mục không được để trống");
        }

        // Làm sạch dữ liệu - xóa khoảng trắng
        String name = dto.getName().trim();
        String description = isBlank(dto.getDescription()) ? null : dto.getDescription().trim();

        // Giới hạn độ dài tên danh mục và mô tả
        if (name.length() > MAX_NAME_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Tên danh mục tối đa 100 ký tự");
        }
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mô tả danh mục tối đa 1000 ký tự");
        }

        Category updated = db.inTransaction(() -> {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));

            // Loại trừ chính bản ghi hiện tại (id) khi kiểm tra trùng tên
            if (categoryRepository.existsByName(name, id)) {
                throw new UserFriendlyException(ErrorCodes.FOUND, "Tên danh mục đã tồn tại");
            }

            category.setName(name);
            category.setDescription(description);
            return categoryRepository.save(category);
        });

        return mapper.map(updated, GetCategoryResponseDto.class);
    }
}