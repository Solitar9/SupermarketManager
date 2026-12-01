package com.src.Service.Impl;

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

public class CategoryServiceImpl extends BaseService implements CategoryService {

    private final CategoryRepository categoryRepository;

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 1000;

    public CategoryServiceImpl(SpDbContext db, CategoryRepository categoryRepository) {
        super(db);
        this.categoryRepository = categoryRepository;
    }


    @Override
    public GetCategoryResponseDto create(CreateCategoryRequestDto dto) {
        logger.info("create, name = " + (dto == null ? null : dto.getName()));

        // Dữ liệu đã chuẩn hoá để riêng ra biến, không sửa lại dto đầu vào
        String name = dto.getName().trim();
        String description = isBlank(dto.getDescription()) ? null : dto.getDescription().trim();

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

    //Lấy danh sách danh mục và phân trang
    @Override
    public BaseResponsePagingDto<GetCategoryResponseDto> findPaging(GetPagingCategoryRequestDto dto) {
        logger.info("findPaging, pageSize =" + dto.getPageSize() + ", pageNumber=" + dto.getPageNumber() + ", keyWord=" + dto.getKeyword());

        return db.inTransaction(() -> {
            List<Category> categories = categoryRepository.findPaging(dto);
            BaseResponsePagingDto<GetCategoryResponseDto> result = new BaseResponsePagingDto<>();
            result.setItems(categories.stream().map(category -> mapper.map(category, GetCategoryResponseDto.class)).toList());
            result.setTotalItems((int) categoryRepository.countPaging(dto));
            return result;
        });
    }
    
    // nhận vào một id danh mục và trả về thông tin chi tiết của danh mục đó
    @Override
    public GetCategoryResponseDto findById(Long id) {
    logger.info("findById, id=" + id);

    // Kiểm tra đầu vào trước transaction để tránh mở kết nối DB thừa
    if (id <= 0) {
        throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục");
    }

    Category category = db.inTransaction(() ->
            // Truy vấn theo id; ném lỗi nếu bản ghi không tồn tại
            categoryRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"))
    );

    // Ánh xạ entity sang response DTO trước khi trả về
    return mapper.map(category, GetCategoryResponseDto.class);
    }

    //Xóa danh mục
    @Override
    public void deleteCategory(Long id) {
        logger.info("deleteCategory, id =" + id);
        db.runInTransaction(() -> {
            if (categoryRepository.findById(id).isEmpty()) {
                throw new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục");
            } else {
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

        //kiểm tra dto null
        if (dto == null || isBlank(dto.getName())) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Tên danh mục không được để trống");
        }

        //làm sạch dữ liệu - xóa khoảng trắng
        String name = dto.getName().trim();
        String description = isBlank(dto.getDescription()) ? null : dto.getDescription().trim();

        //giới hạn độ dài tên danh mục và mô tả
        if (name.length() > MAX_NAME_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Tên danh mục tối đa 100 ký tự");
        }
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new UserFriendlyException(ErrorCodes.BAD_REQUEST, "Mô tả danh mục tối đa 1000 ký tự");
        }

        Category updated = db.inTransaction(() -> {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new UserFriendlyException(ErrorCodes.NOT_FOUND, "Không tìm thấy danh mục"));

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

