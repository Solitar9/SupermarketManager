import { Category, SaveCategoryRequest } from '@/models/category.models';
import { IBaseRequestPaging, IBaseResponse, IBaseResponsePaging, IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class CategoryService {
    private http = inject(HttpClient);
    private api = '/api/category';

    // Lấy danh mục có phân trang và tìm theo từ khóa
    getPaging(request: IBaseRequestPaging) {
        let params = new HttpParams().set('pageSize', request.pageSize).set('pageNumber', request.pageNumber);
        if (request.keyword) params = params.set('keyword', request.keyword);
        return this.http.get<IBaseResponsePaging<Category>>(this.api, { params });
    }

    // Lấy toàn bộ danh mục (pageSize = -1)
    getAll() {
        return this.getPaging({ pageSize: -1, pageNumber: 1 });
    }

    // Thêm danh mục
    create(body: SaveCategoryRequest) {
        return this.http.post<IBaseResponseWithData<Category>>(this.api, body);
    }

    // Sửa danh mục
    update(id: number, body: SaveCategoryRequest) {
        return this.http.put<IBaseResponseWithData<Category>>(`${this.api}/${id}`, body);
    }

    // Xóa danh mục
    delete(id: number) {
        return this.http.delete<IBaseResponse>(`${this.api}/${id}`);
    }
}
