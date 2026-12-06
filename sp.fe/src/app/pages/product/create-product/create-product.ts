import { Category } from '@/models/category.models';
import { CreateProductRequest } from '@/models/product.models';
import { ImageDraft, ImagePicker } from '@/pages/product/image-picker/image-picker';
import { PRODUCT_MESSAGES } from '@/pages/product/product-validation';
import { ProductService } from '@/services/product.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';

type CreateFormValue = Omit<CreateProductRequest, 'images'>;

@Component({
    selector: 'app-create-product',
    imports: [...SharedImports, ImagePicker],
    templateUrl: './create-product.html'
})
export class CreateProduct extends BaseComponent {
    private productService = inject(ProductService);
    private fb = inject(FormBuilder);

    @Input() categories: Category[] = [];
    @Output() saved = new EventEmitter<void>();

    dialogVisible = false;
    images = new ImageDraft();

    // Khởi tạo form thêm mới
    constructor() {
        super();
        this.form = this.fb.group({
            code: ['', [Validators.required, Validators.pattern(/\S/)]],
            name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
            categoryId: [null, Validators.required],
            price: [null, [Validators.required, Validators.min(1)]],
            unit: ['', [Validators.required, Validators.pattern(/\S/)]]
        });
        this.ValidationMessages = PRODUCT_MESSAGES;
    }

    // Mở form trống, có thể chọn sẵn danh mục
    open(categoryId: number | null = null) {
        this.form.reset({ code: '', name: '', categoryId, price: null, unit: '' });
        this.images = new ImageDraft();
        this.dialogVisible = true;
    }

    // Gửi mặt hàng mới lên backend
    save() {
        if (this.isFormInvalid() || this.images.reading() > 0) return;

        const value = this.form.getRawValue() as CreateFormValue;
        const body: CreateProductRequest = {
            code: value.code.trim(),
            name: value.name.trim(),
            categoryId: value.categoryId,
            price: value.price,
            unit: value.unit.trim(),
            images: this.images.items().map((image) => image.request)
        };

        let saved = false;
        this.loading = true;
        this.productService
            .create(body)
            .subscribe({
                next: (res) => {
                    saved = this.isResponseSucceed(res, true, 'Thêm mặt hàng thành công');
                },
                error: (resErr: HttpErrorResponse) => this.messageError(resErr?.error?.message)
            })
            .add(() => {
                this.loading = false;
                if (!saved) return;
                this.dialogVisible = false;
                this.saved.emit();
            });
    }
}
