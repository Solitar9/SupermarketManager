import { IBaseRequestPaging } from "@/shared/models/request-paging.base.models";

export interface ICreateCategory {
    name: string;
    description: string;
}

export interface IGetCategory {
    id: number;
    name: string;
    description: string;
}

export interface IGetPagingCategory  extends IBaseRequestPaging{}
export interface IUpdateCategory extends ICreateCategory {}