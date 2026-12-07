import { Product } from '@/models/product.models';
import { TagSeverity } from '@/shared/models/data-table.models';

export type ProductView = Product & {
    priceText: string;
    stockText: string;
    stockSeverity: TagSeverity;
    statusLabel: string;
};

// Định dạng giá kiểu Việt Nam
export function formatPrice(price: number): string {
    return `${price.toLocaleString('vi-VN')} đ`;
}

// Thêm các trường hiển thị cho một mặt hàng (tồn dưới 10 là sắp hết)
export function toProductView(product: Product): ProductView {
    const stock = product.stockQuantity;
    return {
        ...product,
        priceText: formatPrice(product.price),
        stockText: stock === 0 ? 'Hết hàng' : stock < 10 ? `Sắp hết: ${stock}` : `Còn ${stock}`,
        stockSeverity: stock === 0 ? 'danger' : stock < 10 ? 'warn' : 'success',
        statusLabel: product.active ? 'Đang kinh doanh' : 'Ngừng kinh doanh'
    };
}
