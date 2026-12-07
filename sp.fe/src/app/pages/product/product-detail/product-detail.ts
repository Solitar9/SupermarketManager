import { Category } from '@/models/category.models';
import { ProductDetail } from '@/models/product.models';
import { formatPrice } from '@/pages/components/product-view';
import { ProductService } from '@/services/product.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { DrawerModule } from 'primeng/drawer';

@Component({
    selector: 'app-product-detail',
    imports: [...SharedImports, DrawerModule],
    templateUrl: './product-detail.html'
})
export class ProductDetailDrawer extends BaseComponent {
    private productService = inject(ProductService);

    @Input() categories: Category[] = [];
    @Output() edit = new EventEmitter<number>();
    @Output() deleted = new EventEmitter<void>();

    formatPrice = formatPrice;
    drawerVisible = false;
    product: ProductDetail | null = null;
    imageIndex = 0;

    // Lấy chi tiết rồi mở ngăn bên phải
    open(id: number) {
        this.loading = true;
        this.productService
            .getById(id)
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.product = res.data;
                    this.imageIndex = 0;
                    this.drawerVisible = true;
                },
                error: (resErr: HttpErrorResponse) => this.messageError(resErr?.error?.message)
            })
            .add(() => (this.loading = false));
    }

    // Lấy tên danh mục của mặt hàng
    categoryName() {
        return this.categories.find((c) => c.id === this.product?.categoryId)?.name ?? '';
    }

    // Đóng ngăn và mở form sửa
    editProduct() {
        if (!this.product) return;
        this.drawerVisible = false;
        this.edit.emit(this.product.id);
    }

    // Hỏi lại rồi xóa mặt hàng
    remove() {
        const product = this.product;
        if (!product) return;
        this.confirmDelete({ header: 'Xóa mặt hàng', message: `Bạn có chắc muốn xóa "${product.name}"?` }, () => {
            let done = false;
            this.loading = true;
            this.productService
                .delete(product.id)
                .subscribe({
                    next: (res) => {
                        done = this.isResponseSucceed(res, true, 'Xóa mặt hàng thành công');
                    },
                    error: (resErr: HttpErrorResponse) => this.messageError(resErr?.error?.message)
                })
                .add(() => {
                    this.loading = false;
                    if (!done) return;
                    this.drawerVisible = false;
                    this.deleted.emit();
                });
        });
    }
}
