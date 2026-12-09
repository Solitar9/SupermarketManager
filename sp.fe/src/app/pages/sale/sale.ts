import { IGetCategory } from '@/models/category.models';
import { OrderDetail } from '@/models/order.models';
import { Product } from '@/models/product.models';
import { formatPrice, isExpired, stockTagClass } from '@/pages/product/product.utils';
import { TransferDialog } from '@/pages/order/transfer-dialog/transfer-dialog';
import { CategoryService } from '@/services/category.service';
import { OrderService } from '@/services/order.service';
import { ProductService } from '@/services/product.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { SharedImports } from '@/shared/import.shared';
import { Utils } from '@/shared/utils';
import { Component, ElementRef, HostListener, inject, ViewChild } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { SelectButtonModule } from 'primeng/selectbutton';

type CartLine = { product: Product; quantity: number };

// Bỏ dấu để gõ "sua" vẫn ra "Sữa"
const plain = (text: string) =>
    text
        .toLowerCase()
        .normalize('NFD')
        .replace(/\p{M}/gu, '')
        .replace(/đ/g, 'd');

@Component({
    selector: 'app-sale',
    imports: [...SharedImports, Breadcrumb, SelectButtonModule, TransferDialog],
    templateUrl: './sale.html'
})
export class SalePage extends BaseComponent {
    private _productService = inject(ProductService);
    private _categoryService = inject(CategoryService);
    private _orderService = inject(OrderService);

    readonly formatPrice = formatPrice;
    readonly isExpired = isExpired;
    readonly stockTagClass = stockTagClass;

    @ViewChild(TransferDialog) transferDialog?: TransferDialog;
    @ViewChild('search') search?: ElementRef<HTMLInputElement>;

    readonly METHODS = [
        { value: 'CASH', label: 'Tiền mặt' },
        { value: 'SEPAY', label: 'Chuyển khoản' }
    ];
    method = 'CASH';

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    breadcrumbs: MenuItem[] = [{ label: 'Bán hàng' }, { label: 'Bán tại quầy' }];

    keyword = '';
    categories: IGetCategory[] = [];
    categoryId: number | null = null; // null là xem tất cả
    products: Product[] = []; // mặt hàng đang kinh doanh
    cart: CartLine[] = [];
    receivedAmount: number | null = null;
    saving = false;

    paidOrder: OrderDetail | null = null; // đơn vừa thanh toán, hiện phiếu tiền thối
    paidVisible = false;

    override ngOnInit(): void {
        this.loadCategories();
        this.loadProducts();
    }

    // F2: nhảy vào ô tìm hàng. F9: thu tiền
    @HostListener('window:keydown', ['$event'])
    onShortcut(event: KeyboardEvent) {
        if (event.key === 'F2') {
            event.preventDefault();
            this.search?.nativeElement.focus();
        } else if (event.key === 'F9' && !this.saving && !this.paidVisible) {
            event.preventDefault();
            this.onCheckout(true);
        }
    }

    // Đang gõ tìm thì tìm trong mọi danh mục, không gõ thì lọc theo danh mục đang chọn
    get filteredProducts(): Product[] {
        const key = plain(this.keyword.trim());
        if (key) return this.products.filter((p) => plain(`${p.code} ${p.name}`).includes(key));
        return this.categoryId === null ? this.products : this.products.filter((p) => p.categoryId === this.categoryId);
    }

    get total(): number {
        return this.cart.reduce((sum, line) => sum + line.product.salePrice * line.quantity, 0);
    }

    get itemCount(): number {
        return this.cart.reduce((sum, line) => sum + line.quantity, 0);
    }

    get change(): number {
        return (this.receivedAmount ?? 0) - this.total;
    }

    // Gợi ý tiền khách hay đưa: đúng số tiền và các tờ tiền lớn hơn gần nhất
    get cashSuggestions(): number[] {
        const total = this.total;
        if (total <= 0) return [];
        const rounded = [10000, 20000, 50000, 100000, 200000, 500000].map((note) => Math.ceil(total / note) * note);
        return [...new Set([total, ...rounded])].sort((a, b) => a - b).slice(0, 5);
    }

    // Các mặt hàng trong giỏ đang còn lô quá hạn
    get expiredLines(): CartLine[] {
        return this.cart.filter((line) => isExpired(line.product.nearestExpiry));
    }

    // Số lượng đang có trong giỏ, hiện lên góc thẻ mặt hàng
    quantityInCart(productId: number): number {
        return this.cart.find((line) => line.product.id === productId)?.quantity ?? 0;
    }

    // Các thẻ danh mục kèm số mặt hàng, thẻ đầu là "Tất cả"
    get categoryTabs() {
        const tabs = this.categories.map((c) => ({ id: c.id as number | null, name: c.name, imageUrl: c.imageUrl, count: this.products.filter((p) => p.categoryId === c.id).length }));
        return [{ id: null, name: 'Tất cả', imageUrl: null, count: this.products.length }, ...tabs];
    }

    // Đang gõ tìm thì kết quả lấy từ mọi danh mục nên không tô thẻ nào
    isSelected(id: number | null): boolean {
        return !this.keyword && this.categoryId === id;
    }

    selectCategory(id: number | null) {
        this.categoryId = id;
        this.keyword = '';
    }

    loadCategories() {
        this._categoryService.findPaging({ pageNumber: this.START_PAGE_NUMBER, pageSize: -1 }).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.categories = res.data.items;
            },
            error: (resErr) => this.messageHttpError(resErr)
        });
    }

    loadProducts() {
        this.loading = true;
        this._productService
            .findPaging({ pageNumber: this.START_PAGE_NUMBER, pageSize: -1, active: true })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.products = res.data.items;
                },
                error: (resErr) => this.messageHttpError(resErr)
            })
            .add(() => (this.loading = false));
    }

    // Enter trong ô tìm: thêm luôn mặt hàng đầu tiên tìm được rồi xoá ô để gõ món tiếp
    onSearchEnter() {
        const first = this.keyword.trim() ? this.filteredProducts[0] : undefined;
        if (!first) return;
        this.onPick(first);
        this.keyword = '';
    }

    // Bấm mặt hàng: thêm vào giỏ hoặc tăng số lượng, không vượt tồn
    onPick(product: Product) {
        if (product.stockQuantity <= 0) {
            this.messageWarning(`${product.name} đã hết hàng`);
            return;
        }
        const line = this.cart.find((l) => l.product.id === product.id);
        if (!line) {
            this.cart.push({ product, quantity: 1 });
        } else if (line.quantity < product.stockQuantity) {
            line.quantity++;
        } else {
            this.messageWarning(`Chỉ còn ${product.stockQuantity} ${product.unit}`);
        }
    }

    // Giảm về 0 thì bỏ khỏi giỏ
    changeQuantity(index: number, step: number) {
        const line = this.cart[index];
        const quantity = (line.quantity || 0) + step;
        if (quantity <= 0) {
            this.removeLine(index);
        } else if (quantity > line.product.stockQuantity) {
            this.messageWarning(`Chỉ còn ${line.product.stockQuantity} ${line.product.unit}`);
        } else {
            line.quantity = quantity;
        }
    }

    removeLine(index: number) {
        this.cart.splice(index, 1);
    }

    clearCart() {
        this.cart = [];
        this.receivedAmount = null;
    }

    // payNow = false: chỉ lưu đơn chờ. payNow = true: tạo đơn rồi thu tiền
    onCheckout(payNow: boolean) {
        if (this.cart.length === 0 || this.cart.some((l) => !l.quantity)) {
            this.messageWarning('Giỏ hàng trống hoặc có dòng chưa nhập số lượng');
            return;
        }
        const cash = this.method === 'CASH';
        // Không nhập tiền khách đưa nghĩa là khách đưa vừa đủ
        const received = this.receivedAmount ?? this.total;
        if (payNow && cash && received < this.total) {
            this.messageWarning('Tiền khách đưa chưa đủ');
            return;
        }

        this.saving = true;
        this._orderService.create({ items: this.cart.map((l) => ({ productId: l.product.id, quantity: l.quantity })) }).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) {
                    this.saving = false;
                    return;
                }
                if (!payNow) {
                    this.finish(`Đã lưu đơn ${res.data.code}, thanh toán ở trang Đơn hàng`);
                    return;
                }
                if (cash) {
                    this.pay(res.data, received);
                    return;
                }
                this.finish('');
                this.transferDialog?.open(res.data.id, () => this.messageWarning(`Đơn ${res.data.code} đang chờ thanh toán, xử lý ở trang Đơn hàng`));
            },
            error: (resErr) => {
                this.saving = false;
                this.messageHttpError(resErr);
                this.loadProducts();
            }
        });
    }

    pay(order: OrderDetail, received: number) {
        this._orderService.payCash(order.id, received).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.paidOrder = res.data;
                this.paidVisible = true;
                this.finish('Thanh toán thành công');
            },
            error: (resErr) => {
                // Đơn đã tạo: dọn giỏ để không tạo trùng khi bấm lại
                this.messageHttpError(resErr);
                this.finish('');
                this.messageWarning(`Đơn ${order.code} đang chờ thanh toán, xử lý ở trang Đơn hàng`);
            }
        });
    }

    // Tải hoá đơn PDF
    onDownloadInvoice(id: number, code: string) {
        this._orderService.invoice(id).subscribe({
            next: (file) => Utils.downloadFile(file, `hoa-don-${code}.pdf`),
            error: () => this.messageError('Không tải được hoá đơn')
        });
    }

    // Đóng phiếu tiền thối, sẵn sàng cho khách tiếp theo
    nextCustomer() {
        this.paidVisible = false;
        this.method = 'CASH';
        this.categoryId = null;
        this.search?.nativeElement.focus();
    }

    // Dọn giỏ và tải lại tồn kho
    finish(message: string) {
        this.saving = false;
        if (message) this.messageSuccess(message);
        this.clearCart();
        this.keyword = '';
        this.loadProducts();
    }
}
