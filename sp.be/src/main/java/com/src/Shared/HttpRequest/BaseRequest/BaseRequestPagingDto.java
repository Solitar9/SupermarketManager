package com.src.Shared.HttpRequest.BaseRequest;

import java.util.ArrayList;
import java.util.List;

// Tham số phân trang và tìm kiếm dùng chung cho các API lấy danh sách
public class BaseRequestPagingDto {

    private int pageSize = PagingExtension.DEFAULT_PAGE_SIZE; // không truyền thì lấy tất cả
    private int pageNumber; // bắt đầu từ 1
    private String keyword;
    private List<String> sort = new ArrayList<>();

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword == null ? null : keyword.trim();
    }

    public List<String> getSort() {
        return sort;
    }

    public void setSort(List<String> sort) {
        this.sort = sort;
    }

    // Số bản ghi cần bỏ qua, vd trang 3, mỗi trang 10 bản ghi -> bỏ qua 20
    public int getSkip() {
        int skip = (pageNumber - 1) * pageSize;
        return Math.max(skip, 0);
    }
}
