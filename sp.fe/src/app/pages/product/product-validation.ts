// Thông báo kiểm tra dữ liệu dùng chung cho form thêm và sửa mặt hàng
export const PRODUCT_MESSAGES: Record<string, Record<string, string>> = {
    code: { required: 'Vui lòng nhập mã hàng', pattern: 'Mã hàng không được để trống' },
    name: {
        required: 'Vui lòng nhập tên mặt hàng',
        pattern: 'Tên mặt hàng không được để trống',
        maxlength: 'Tên mặt hàng tối đa 100 ký tự'
    },
    categoryId: { required: 'Vui lòng chọn danh mục' },
    price: { required: 'Vui lòng nhập giá', min: 'Giá phải lớn hơn 0' },
    unit: { required: 'Vui lòng nhập đơn vị tính', pattern: 'Đơn vị tính không được để trống' }
};
