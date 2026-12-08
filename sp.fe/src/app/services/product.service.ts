import { CreateProductRequest, CreateProductResponse, Product, ProductDetail, ProductPagingRequest, UpdateProductRequest, UpdateProductResponse } from '@/models/product.models';
import { IBaseResponse, IBaseResponsePaging, IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({
    providedIn: 'root'
})
export class ProductService {
    api = '/api/products';
    http = inject(HttpClient);

    // GET /api/products: danh sách mặt hàng có phân trang, tìm theo mã/tên, lọc theo danh mục và trạng thái
    findPaging(query: ProductPagingRequest) {
        let params = new HttpParams().set('pageNumber', query.pageNumber).set('pageSize', query.pageSize).set('keyword', query.keyword || '');

        (query.sort ?? []).forEach((s) => {
            params = params.append('sort', s);
        });
        if (query.categoryId != null) {
            params = params.set('categoryId', query.categoryId);
        }
        if (query.active != null) {
            params = params.set('active', query.active);
        }

        if (query.tag) {
            params = params.set('tag', query.tag);
        }

        return this.http.get<IBaseResponsePaging<Product>>(this.api, { params });
    }

    // GET /api/products/{id}: chi tiết mặt hàng kèm danh sách ảnh và link xem ảnh mới
    findById(id: number) {
        return this.http.get<IBaseResponseWithData<ProductDetail>>(`${this.api}/${id}`);
    }

    // POST /api/products: thêm mặt hàng, ảnh gửi dạng Base64
    create(body: CreateProductRequest) {
        return this.http.post<IBaseResponseWithData<CreateProductResponse>>(this.api, body);
    }

    // PUT /api/products/{id}: sửa mặt hàng, images là ảnh thêm mới, deletedImageIds là id ảnh cần xoá
    update(id: number, body: UpdateProductRequest) {
        return this.http.put<IBaseResponseWithData<UpdateProductResponse>>(`${this.api}/${id}`, body);
    }

    // PUT /api/products/{id}/discount: đặt phần trăm giảm giá, 0 là bỏ giảm
    updateDiscount(id: number, discountPercent: number) {
        return this.http.put<IBaseResponseWithData<ProductDetail>>(`${this.api}/${id}/discount`, { discountPercent });
    }

    // DELETE /api/products/{id}: xoá mặt hàng theo id
    delete(id: number) {
        return this.http.delete<IBaseResponse>(`${this.api}/${id}`);
    }
}
