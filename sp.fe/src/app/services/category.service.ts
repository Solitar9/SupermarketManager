import { ICreateCategory, IGetCategory, IGetPagingCategory, IUpdateCategory } from '@/models/category.models';
import { IBaseResponse, IBaseResponsePaging, IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({
    providedIn: 'root'
})
export class CategoryService {
    api = '/api/categories';
    http = inject(HttpClient);

    // GET /api/categories: danh sách danh mục có phân trang, tìm theo tên (keyword)
    findPaging(query: IGetPagingCategory) {
        const params: any = {
            pageNumber: query.pageNumber,
            pageSize: query.pageSize,
            keyword: query.keyword || '',
            sort: query.sort || []
        };

        return this.http.get<IBaseResponsePaging<IGetCategory>>(this.api, {
            params
        });
    }

    // POST /api/categories: thêm danh mục
    create(body: ICreateCategory) {
        return this.http.post<IBaseResponseWithData<IGetCategory>>(this.api, body);
    }
     // PUT /api/categories/{id}: cập nhật danh mục theo id
    update(id: number, body: IUpdateCategory) {
        return this.http.put<IBaseResponseWithData<IGetCategory>>(`${this.api}/${id}`, body);
    }

    // DELETE /api/categories/{id}: xoá danh mục theo id
    delete(id: number) {
        return this.http.delete<IBaseResponse>(`${this.api}/${id}`);
    }
}
