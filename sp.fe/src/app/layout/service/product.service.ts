import { CreateProductRequest, CreateProductResponse, Product, ProductDetail, ProductPagingRequest, UpdateProductRequest, UpdateProductResponse } from '@/models/product.models';
import { IBaseResponse, IBaseResponsePaging, IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ProductService {
    private http = inject(HttpClient);
    private api = '/api/products';

    // Lấy danh sách mặt hàng có phân trang, tìm kiếm và lọc
    getPaging(request: ProductPagingRequest) {
        let params = new HttpParams().set('pageSize', request.pageSize).set('pageNumber', request.pageNumber);
        if (request.keyword) params = params.set('keyword', request.keyword);
        if (request.categoryId != null) params = params.set('categoryId', request.categoryId);
        if (request.active != null) params = params.set('active', request.active);
        return this.http.get<IBaseResponsePaging<Product>>(this.api, { params });
    }

    // Lấy chi tiết một mặt hàng kèm ảnh
    getById(id: number) {
        return this.http.get<IBaseResponseWithData<ProductDetail>>(`${this.api}/${id}`);
    }

    // Thêm mặt hàng mới
    create(body: CreateProductRequest) {
        return this.http.post<IBaseResponseWithData<CreateProductResponse>>(this.api, body);
    }

    // Sửa mặt hàng
    update(id: number, body: UpdateProductRequest) {
        return this.http.put<IBaseResponseWithData<UpdateProductResponse>>(`${this.api}/${id}`, body);
    }

    // Xóa mặt hàng
    delete(id: number) {
        return this.http.delete<IBaseResponse>(`${this.api}/${id}`);
    }
}
