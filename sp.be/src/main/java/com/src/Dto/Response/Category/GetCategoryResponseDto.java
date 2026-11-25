package com.src.Dto.Response.Category;

public class GetCategoryResponseDto {
    private Long id;
    private String name;
    private String description;


    public  Long getId(){
        return  id;
    }
    public void setId(Long id){
        this.id = id;
    }
    public String getName(){ //lấy tên danh mục
        return name;
    }

    public void setName(String name) { //tạo tên cho danh mục hàng mới(hoặc thay đổi tên danh mục hàng cũ)
        this.name = name;
    }

    public String getDescription() {  //lấy mô tả của danh mục hàng
        return description;
    }

    public void setDescription(String description) { //Tạo mô tả cho danh mục hàng
        this.description = description;
    }
}
