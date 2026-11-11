package com.src.Shared.HttpRequest.BaseRequest;

import jakarta.persistence.TypedQuery;

public final class PagingExtension {

    // pageSize = -1 nghĩa là lấy tất cả, không phân trang
    public static final int DEFAULT_PAGE_SIZE = -1;

    private PagingExtension() {
    }

    // Gắn OFFSET (bỏ qua) và LIMIT (số lượng) vào câu truy vấn
    public static <T> TypedQuery<T> paging(TypedQuery<T> query, BaseRequestPagingDto input) {
        if (input.getPageSize() != DEFAULT_PAGE_SIZE) {
            query.setFirstResult(input.getSkip());
            query.setMaxResults(input.getPageSize());
        }
        return query;
    }

}
