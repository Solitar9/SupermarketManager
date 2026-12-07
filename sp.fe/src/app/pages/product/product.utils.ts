import { Product, ProductRow } from '@/models/product.models';
import { TagSeverity } from '@/shared/models/data-table.models';
import { Utils } from '@/shared/utils';

const LOW_STOCK = 10; // tồn kho dưới mức này được coi là sắp hết

// Định dạng giá tiền kiểu Việt Nam, ví dụ 12.000 đ
export function formatPrice(price: number): string {
    return `${Utils.transformMoney(price)} đ`;
}

// Nhãn tồn kho: Hết hàng, Sắp hết: n hoặc Còn n
export function stockText(quantity: number): string {
    if (quantity <= 0) return 'Hết hàng';
    return quantity < LOW_STOCK ? `Sắp hết: ${quantity}` : `Còn ${quantity}`;
}

// Màu p-tag của tồn kho: đỏ khi hết, vàng khi sắp hết, xanh khi còn nhiều
export function stockSeverity(quantity: number): TagSeverity {
    if (quantity <= 0) return 'danger';
    return quantity < LOW_STOCK ? 'warn' : 'success';
}

// Class màu của nhãn tồn kho trên thẻ mặt hàng
export function stockTagClass(quantity: number): string {
    if (quantity <= 0) return 'bg-red-100 text-red-800 dark:bg-red-900/40 dark:text-red-300';
    if (quantity < LOW_STOCK) return 'bg-amber-100 text-amber-800 dark:bg-amber-900/40 dark:text-amber-300';
    return 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/40 dark:text-emerald-300';
}

// Chữ trạng thái kinh doanh của mặt hàng
export function statusText(active: boolean): string {
    return active ? 'Đang kinh doanh' : 'Ngừng kinh doanh';
}

// Thêm các chữ hiển thị (giá, tồn kho, trạng thái) vào một mặt hàng của danh sách
export function toProductRow(product: Product): ProductRow {
    return {
        ...product,
        priceText: formatPrice(product.price),
        stockText: stockText(product.stockQuantity),
        statusText: statusText(product.active)
    };
}
