// Tham số phân trang gửi lên BE (BaseRequestPagingDto).
// Luôn phải gửi pageSize: không gửi thì BE hiểu là 0 và trả danh sách rỗng, pageSize = -1 là lấy tất cả
export interface IBaseRequestPaging {
    pageSize: number;
    pageNumber: number; // bắt đầu từ 1
    keyword?: string;
    sort?: string[]; // gửi dạng ?sort=a&sort=b
}

export type IBaseResponse = {
    status: string;
    code: number;
    message: string;
};

export type IBaseResponseWithData<T> = IBaseResponse & {
    data: T;
};

export type IBaseResponsePaging<T> = IBaseResponse & {
    data: IBaseResponsePagingData<T>;
};

export type IBaseResponsePagingData<T> = {
    customData: any;
    items: T[];
    totalItems: number;
};
