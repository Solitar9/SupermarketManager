import { IBaseRequestPaging } from "@/shared/models/request-paging.base.models";

export interface ICreateCategory {
    name: string;
    description: string;
}

export interface IGetCategory {
    id: number;
    name: string;
    description: string;
    productCount?: number; // số mặt hàng của danh mục, chỉ có khi backend bổ sung vào response
}

export interface IGetPagingCategory  extends IBaseRequestPaging{}
export interface IUpdateCategory extends ICreateCategory {}
export type Category = {
    id: number;
    name: string;
    description: string;
};

export type SaveCategoryRequest = {
    name: string;
    description: string;
};
