import { IBaseRequestPaging } from '@/shared/models/request-paging.base.models';

export type Product = {
    id: number;
    code: string;
    name: string;
    categoryId: number;
    categoryName: string;
    price: number;
    unit: string;
    stockQuantity: number;
    active: boolean;
    thumbnailObjectKey: string | null;
    thumbnailUrl?: string | null; // chỉ có khi backend bổ sung link ảnh đại diện
};

export type ProductImage = {
    id: number;
    objectKey: string;
    sortOrder: number;
    url: string;
};

export type ProductDetail = Omit<Product, 'categoryName' | 'thumbnailObjectKey' | 'thumbnailUrl'> & {
    images: ProductImage[];
};

// Response của POST (UpdateProductResponseDto của PUT không có code)
export type CreateProductResponse = Pick<ProductDetail, 'id' | 'code' | 'name' | 'categoryId' | 'price' | 'unit' | 'images'>;

export type UpdateProductResponse = Omit<CreateProductResponse, 'code'> & {
    active: boolean;
};

export type ImageRequest = {
    fileName: string;
    contentType: string;
    data: string; // Base64, không kèm tiền tố data:...;base64,
};

export type CreateProductRequest = {
    code: string;
    name: string;
    categoryId: number;
    price: number;
    unit: string;
    images: ImageRequest[];
};

export type UpdateProductRequest = Omit<CreateProductRequest, 'code'> & {
    active: boolean;
    deletedImageIds: number[];
};

export type ProductPagingRequest = IBaseRequestPaging & {
    categoryId?: number | null;
    active?: boolean | null;
};

// Một ảnh đang hiển thị trong form: ảnh cũ có id (payload null), ảnh mới có payload để gửi lên BE (id null)
export type ProductFormImage = {
    id: number | null;
    previewUrl: string;
    payload: ImageRequest | null;
};

// Giá trị các ô nhập của form thêm/sửa mặt hàng
export type ProductFormValue = {
    code: string;
    name: string;
    categoryId: number;
    price: number;
    unit: string;
    active: boolean;
};

// Một mặt hàng của danh sách kèm các chữ đã định dạng sẵn để hiện lên bảng
export type ProductRow = Product & {
    priceText: string;
    stockText: string;
    statusText: string;
};

// Loại thay đổi mà component form/chi tiết báo lên trang: đã lưu hoặc đã xoá
export type ProductChangeKind = 'saved' | 'deleted';
