import { Category } from '@/models/category.models';
import { ProductImage, UpdateProductRequest } from '@/models/product.models';
import { ImageDraft, ImagePicker } from '@/pages/product/image-picker/image-picker';
import { PRODUCT_MESSAGES } from '@/pages/product/product-validation';
import { ProductService } from '@/services/product.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';

type UpdateFormValue = Omit<UpdateProductRequest, 'images' | 'deletedImageIds'>;

@Component({
    selector: 'app-update-product',
    imports: [...SharedImports, ImagePicker],
    templateUrl: './update-product.html'
})
export class UpdateProduct extends BaseComponent {
    private productService = inject(ProductService);
    private fb = inject(FormBuilder);

    @Input() categories: Category[] = [];
    @Output() saved = new EventEmitter<void>();

    dialogVisible = false;
    private id = 0;
    code = '';
    existingImages: ProductImage[] = [];
    deletedImageIds: number[] = [];
    images = new ImageDraft();

    // Khởi tạo form sửa
    constructor() {
        super();
        this.form = this.fb.group({
            name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
            categoryId: [null, Validators.required],
            price: [null, [Validators.required, Validators.min(1)]],
            unit: ['', [Validators.required, Validators.pattern(/\S/)]],
            active: [true]
        });
        this.ValidationMessages = PRODUCT_MESSAGES;
    }

    // Lấy chi tiết rồi đổ vào form
    open(id: number) {
        this.loading = true;
        this.productService
            .getById(id)
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.id = id;
                    this.code = res.data.code;
                    this.form.reset();
                    this.form.patchValue(res.data);
                    this.existingImages = res.data.images ?? [];
                    this.deletedImageIds = [];
                    this.images = new ImageDraft();
                    this.dialogVisible = true;
                },
                error: (resErr: HttpErrorResponse) => this.messageError(resErr?.error?.message)
            })
            .add(() => (this.loading = false));
    }

    // Gỡ ảnh đã lưu và ghi nhớ id để xóa khi bấm Lưu
    removeExistingImage(image: ProductImage) {
        this.deletedImageIds.push(image.id);
        this.existingImages = this.existingImages.filter((item) => item.id !== image.id);
    }

    // Gửi thay đổi lên backend
    save() {
        if (this.isFormInvalid() || this.images.reading() > 0) return;

        const value = this.form.getRawValue() as UpdateFormValue;
        const body: UpdateProductRequest = {
            name: value.name.trim(),
            categoryId: value.categoryId,
            price: value.price,
            unit: value.unit.trim(),
            active: value.active,
            images: this.images.items().map((image) => image.request),
            deletedImageIds: this.deletedImageIds
        };

        let saved = false;
        this.loading = true;
        this.productService
            .update(this.id, body)
            .subscribe({
                next: (res) => {
                    saved = this.isResponseSucceed(res, true, 'Cập nhật mặt hàng thành công');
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
