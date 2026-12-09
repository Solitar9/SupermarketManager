import { IBaseRequestPaging } from "@/shared/models/request-paging.base.models";

export interface ICreateCategory {
    name: string;
    description: string;
    image?: { fileName: string; contentType: string; data: string }; // ảnh mới, bỏ trống thì giữ ảnh cũ
}

export interface IGetCategory {
    id: number;
    name: string;
    description: string | null;
    imageUrl?: string | null;
    productCount?: number; // số mặt hàng của danh mục, chỉ có khi backend bổ sung vào response
}

export interface IGetPagingCategory  extends IBaseRequestPaging{}
export interface IUpdateCategory extends ICreateCategory {}
