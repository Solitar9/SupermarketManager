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

        get("", true, GetPagingCategoryRequestDto.class,
                exchange -> categoryService.findPaging(readQuery(exchange, GetPagingCategoryRequestDto.class)));

        // PUT , sửa danh mục
        put("/{id}", true, UpdateCategoryRequestDto.class,
                exchange -> categoryService.update(
                        pathParamLong(exchange, "id"),
                        readBody(exchange, UpdateCategoryRequestDto.class)));
    }
}
