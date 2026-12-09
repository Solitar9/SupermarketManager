import { IGetCategory } from '@/models/category.models';
import { ProductRow } from '@/models/product.models';
import { CategoryService } from '@/services/category.service';
import { ProductService } from '@/services/product.service';
import { ProductDialogs } from '@/pages/product/product-dialogs';
import { formatPrice, isExpired, PRODUCT_TAGS, stockTagClass, toProductRow, toTags } from '@/pages/product/product.utils';
import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { Component, inject, ViewChild } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { Subscription } from 'rxjs';

@Component({
    selector: 'app-explore',
    imports: [...SharedImports, ProductDialogs, Breadcrumb],
    templateUrl: './explore.html'
})
export class ExplorePage extends BaseComponent {
    private _productService = inject(ProductService);
    private _categoryService = inject(CategoryService);

    @ViewChild(ProductDialogs) dialogs?: ProductDialogs;

    readonly PAGE_SIZE = 12; // số mặt hàng mỗi lần tải

    // Bảng màu luân phiên cho biểu tượng danh mục và khung ảnh mặt hàng
    readonly TONES = [
        'bg-sky-100 text-sky-800 dark:bg-sky-900/40 dark:text-sky-300',
        'bg-violet-100 text-violet-800 dark:bg-violet-900/40 dark:text-violet-300',
        'bg-orange-100 text-orange-800 dark:bg-orange-900/40 dark:text-orange-300',
        'bg-rose-100 text-rose-800 dark:bg-rose-900/40 dark:text-rose-300',
        'bg-green-100 text-green-800 dark:bg-green-900/40 dark:text-green-300'
    ];

    // Hàm định dạng dùng trực tiếp trong template
    readonly formatPrice = formatPrice;
    readonly stockTagClass = stockTagClass;
    readonly toTags = toTags;
    readonly isExpired = isExpired;
    readonly PRODUCT_TAGS = PRODUCT_TAGS;

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    breadcrumbs: MenuItem[] = [{ label: 'Hàng hoá' }, { label: 'Khám phá hàng hoá' }];

    categories: IGetCategory[] = [];
    selectedCategoryId: number | null = null; // danh mục đang chọn, null là tất cả
    selectedTag: string | null = null; // tag đang lọc, null là không lọc
    keyword = '';
    pageNumber = this.START_PAGE_NUMBER;
    products: ProductRow[] = [];
    private productRequest?: Subscription; // lần tải mặt hàng đang chạy

    // Khi mở trang: tải danh mục rồi tải mặt hàng của tất cả danh mục
    override ngOnInit(): void {
        this.loadCategories();
    }

    // Còn mặt hàng chưa tải hết thì hiện nút "Xem thêm"
    get hasMore(): boolean {
        return this.products.length < this.totalRecords;
    }

    // Danh mục đang được chọn, undefined khi chưa có danh mục nào
    get selectedCategory(): IGetCategory | undefined {
        return this.categories.find((c) => c.id === this.selectedCategoryId);
    }

    // Tải toàn bộ danh mục (pageSize = -1), danh mục đang chọn không còn thì về "Tất cả"
    loadCategories() {
        this._categoryService.findPaging({ pageNumber: this.START_PAGE_NUMBER, pageSize: -1 }).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.categories = res.data.items;
                if (!this.selectedCategory) {
                    this.selectedCategoryId = null;
                }
                this.loadProducts(true);
            },
            error: (resErr) => {
                this.messageHttpError(resErr);
            }
        });
    }

    // Tải mặt hàng của danh mục đang chọn: reset = true thì về trang 1 và thay danh sách, ngược lại nối thêm trang kế
    loadProducts(reset: boolean) {
        // Huỷ lần tải trước, tránh kết quả danh mục cũ về chậm đè lên danh mục đang chọn
        this.productRequest?.unsubscribe();
        if (reset) {
            this.pageNumber = this.START_PAGE_NUMBER;
        }
        this.loading = true;

        this.productRequest = this._productService
            .findPaging({
                pageNumber: this.pageNumber,
                pageSize: this.PAGE_SIZE,
                keyword: this.keyword.trim(),
                categoryId: this.selectedCategoryId,
                tag: this.selectedTag
            })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) {
                        this.revertPage(reset);
                        return;
                    }
                    const rows = res.data.items.map(toProductRow);
                    this.products = reset ? rows : [...this.products, ...rows];
                    this.totalRecords = res.data.totalItems;
                },
                error: (resErr) => {
                    this.revertPage(reset);
                    this.messageHttpError(resErr);
                }
            });
        this.productRequest.add(() => {
            this.loading = false;
        });
    }

    // Tải trang kế bị lỗi thì trả pageNumber về trang trước để bấm "Xem thêm" lại được
    revertPage(reset: boolean) {
        if (!reset && this.pageNumber > this.START_PAGE_NUMBER) {
            this.pageNumber--;
        }
    }

    // Bấm danh mục: gọi GET /api/products?categoryId=... và hiện mặt hàng của danh mục đó
    onSelectCategory(categoryId: number | null) {
        this.selectedCategoryId = categoryId;
        this.keyword = '';
        this.loadProducts(true);
    }

    // Bấm tag: lọc theo tag trong danh mục đang chọn
    onSelectTag(tag: string | null) {
        this.selectedTag = tag;
        this.loadProducts(true);
    }

    // Tìm theo từ khoá trong danh mục đang chọn
    onSearch() {
        this.loadProducts(true);
    }

    // Tải thêm trang kế tiếp và nối vào danh sách
    onLoadMore() {
        this.pageNumber++;
        this.loadProducts(false);
    }

    // Bấm "Thêm mặt hàng": mở dialog thêm, chọn sẵn danh mục đang xem
    onAdd() {
        this.dialogs?.openAdd(this.selectedCategoryId);
    }

    // Bấm mặt hàng: gọi GET /api/products/{id} lấy chi tiết rồi mở ngăn kéo
    onViewDetail(row: ProductRow) {
        this.dialogs?.openDetail(row.id);
    }

    // Sau khi lưu hoặc xoá mặt hàng: tải lại danh mục và danh sách
    onProductChanged() {
        this.loadCategories();
    }

    // Lấy class màu theo thứ tự của danh mục trong danh sách
    tone(categoryId: number): string {
        const index = this.categories.findIndex((c) => c.id === categoryId);
        return this.TONES[(index < 0 ? 0 : index) % this.TONES.length];
    }
}
