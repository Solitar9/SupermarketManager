package com.src.Controller;

import com.src.Controller.Base.BaseController;
import com.src.Controller.Filter.AuthFilter;
import com.src.Dto.Request.Category.CreateCategoryRequestDto;
import com.src.Dto.Request.Category.UpdateCategoryRequestDto;
import com.src.Dto.Request.Category.GetPagingCategoryRequestDto;
import com.src.Service.Interface.CategoryService;

public class CategoryController extends BaseController {
    public CategoryController(CategoryService categoryService, AuthFilter authFilter){
        super("/category", authFilter);


        //Post , thêm danh mục
        post("",true, CreateCategoryRequestDto.class,
                exchange -> categoryService.create(readBody(exchange, CreateCategoryRequestDto.class)));

        //Lấy thông tin danh sách danh mục
        get("", true, GetPagingCategoryRequestDto.class,
                exchange -> categoryService.findPaging(readQuery(exchange, GetPagingCategoryRequestDto.class)));
        // GET : xem 1 danh mục.
        get("/{id}", true, exchange -> categoryService.findById(pathParamLong(exchange, "id")));

        //Delete, xóa danh mục theo id
        delete("/{id}", true, exchange -> {
            categoryService.deleteCategory(
                    pathParamLong(exchange, "id")
            );

            return null;
        });
        // PUT /api/category/{id}: sửa tên, mô tả danh mục.
        put("/{id}", true, UpdateCategoryRequestDto.class,
                exchange -> categoryService.update(
                        pathParamLong(exchange, "id"),
                        readBody(exchange, UpdateCategoryRequestDto.class)));
    }
}
