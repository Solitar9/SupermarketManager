package com.src.Service.Impl;

import com.src.External.Storage.Interface.StorageService;
import com.src.Shared.Constant.AppConstants;
import com.src.Shared.Image.ImageDecoder;
import java.util.ArrayList;
import com.src.Shared.HttpRequest.File.FileRequest;
import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.CategoryRepository;
import com.src.Dto.Request.Category.CreateCategoryRequestDto;
import com.src.Dto.Request.Category.UpdateCategoryRequestDto;
import com.src.Dto.Request.Category.GetPagingCategoryRequestDto;
import com.src.Dto.Response.Category.GetCategoryResponseDto;
import com.src.Entity.Category;
import com.src.Exception.UserFriendlyException;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.CategoryService;
import com.src.Shared.HttpRequest.BaseRequest.BaseResponsePagingDto;
import com.src.Shared.HttpRequest.Error.ErrorCodes;


import java.util.List;
import java.util.Optional;

// Xử lý nghiệp vụ cho danh mục hàng hóa (CRUD và phân trang)
public class CategoryServiceImpl extends BaseService implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final StorageService storageService;

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 255;

    // Khởi tạo service với DB context và repository danh mục
    public CategoryServiceImpl(SpDbContext db, CategoryRepository categoryRepository, StorageService storageService) {
        super(db);
        this.storageService = storageService;
        this.categoryRepository = categoryRepository;
    }

    // Tạo mới danh mục sau khi chuẩn hóa dữ liệu và kiểm tra trùng tên
    @Override
    public GetCategoryResponseDto create(CreateCategoryRequestDto dto) {
        logger.info("create, name = " + (dto == null ? null : dto.getName()));

        if (dto == null || isBlank(dto.getName())) {
            throw new UserFriendlyException(ErrorCodes.CATEGORY_NAME_REQUIRED);
        }

        // Dữ liệu đã chuẩn hoá để riêng ra biến, không sửa lại dto đầu vào
        String name = dto.getName().trim();
        String description = isBlank(dto.getDescription()) ? null : dto.getDescription().trim();

        // Giới hạn độ dài tên danh mục và mô tả
        if (name.length() > MAX_NAME_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.CATEGORY_NAME_TOO_LONG);
        }
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.CATEGORY_DESCRIPTION_TOO_LONG);
        }

        List<FileRequest> files = ImageDecoder.decode(dto.getImage() == null ? null : List.of(dto.getImage()));

        Category saved = db.inTransaction(() -> {
            // Thêm mới nên chưa có id, truyền null để kiểm tra trùng với mọi danh mục
            if (categoryRepository.existsByName(name, null)) {
                throw new UserFriendlyException(ErrorCodes.FOUND, "Tên danh mục đã tồn tại");
            }

            Category category = new Category();
            category.setName(name);
            category.setDescription(description);
            // Tải ảnh sau cùng để dữ liệu sai thì không có file thừa trên kho
            if (!files.isEmpty()) {
                category.setImageKey(storageService.upload(AppConstants.CATEGORY_IMAGE_FOLDER, files.get(0)));
            }
            return categoryRepository.save(category);
        });
        return toResponse(saved);
    }

    // Lấy danh sách danh mục và phân trang
    @Override
    public BaseResponsePagingDto<GetCategoryResponseDto> findPaging(GetPagingCategoryRequestDto dto) {
        logger.info("findPaging, pageSize =" + dto.getPageSize() + ", pageNumber=" + dto.getPageNumber() + ", keyWord=" + dto.getKeyword());

        return db.inTransaction(() -> {
            List<Category> categories = categoryRepository.findPaging(dto);
            BaseResponsePagingDto<GetCategoryResponseDto> result = new BaseResponsePagingDto<>();
            // Ánh xạ danh sách entity sang DTO cho trang hiện tại
            result.setItems(categories.stream().map(this::toResponse).toList());
            result.setTotalItems((int) categoryRepository.countPaging(dto));
            return result;
        });
    }

    // Xem 1 danh mục
    @Override
    public GetCategoryResponseDto findById(Long id) {
        logger.info("findById, id=" + id);
        return db.inTransaction(() -> toResponse(categoryRepository.findById(id)
                .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"))));
    }

    // Xóa danh mục nếu tồn tại và không còn mặt hàng trực thuộc
    @Override
    public void deleteCategory(Long id) {
        logger.info("deleteCategory, id =" + id);
        List<String> deletedKeys = new ArrayList<>();
        db.runInTransaction(() -> {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));
            if (categoryRepository.isCategoryUnempty(id)) {
                throw new UserFriendlyException(ErrorCodes.CATEGORY_NOT_EMPTY);
            }
            if (category.getImageKey() != null) {
                deletedKeys.add(category.getImageKey());
            }
            categoryRepository.deleteCategoryById(id);
        });
        storageService.deleteAll(deletedKeys);
    }

    // Sửa danh mục: kiểm tra dữ liệu nhập -> tìm danh mục -> kiểm tra trùng tên với danh mục khác -> lưu.
    @Override
    public GetCategoryResponseDto update(Long id, UpdateCategoryRequestDto dto) {
        logger.info("update category, id = " + id + ", name = " + (dto == null ? null : dto.getName()));

        // Kiểm tra dto null hoặc tên danh mục rỗng
        if (dto == null || isBlank(dto.getName())) {
            throw new UserFriendlyException(ErrorCodes.CATEGORY_NAME_REQUIRED);
        }

        // Làm sạch dữ liệu - xóa khoảng trắng
        String name = dto.getName().trim();
        String description = isBlank(dto.getDescription()) ? null : dto.getDescription().trim();

        // Giới hạn độ dài tên danh mục và mô tả
        if (name.length() > MAX_NAME_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.CATEGORY_NAME_TOO_LONG);
        }
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.CATEGORY_DESCRIPTION_TOO_LONG);
        }

        List<FileRequest> files = ImageDecoder.decode(dto.getImage() == null ? null : List.of(dto.getImage()));
        List<String> replacedKeys = new ArrayList<>();

        Category updated = db.inTransaction(() -> {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));

            // Loại trừ chính bản ghi hiện tại (id) khi kiểm tra trùng tên
            if (categoryRepository.existsByName(name, id)) {
                throw new UserFriendlyException(ErrorCodes.FOUND, "Tên danh mục đã tồn tại");
            }

            category.setName(name);
            category.setDescription(description);
            if (!files.isEmpty()) {
                if (category.getImageKey() != null) {
                    replacedKeys.add(category.getImageKey());
                }
                category.setImageKey(storageService.upload(AppConstants.CATEGORY_IMAGE_FOLDER, files.get(0)));
            }
            return categoryRepository.save(category);
        });
        // Chỉ xoá ảnh cũ sau khi CSDL đã lưu thành công
        storageService.deleteAll(replacedKeys);

        return toResponse(updated);
    }

    // Đổi entity sang DTO kèm link xem ảnh
    protected GetCategoryResponseDto toResponse(Category category) {
        GetCategoryResponseDto response = mapper.map(category, GetCategoryResponseDto.class);
        if (category.getImageKey() != null) {
            response.setImageUrl(storageService.getUrl(category.getImageKey()));
        }
        return response;
    }
}