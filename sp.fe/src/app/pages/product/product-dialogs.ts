import { IGetCategory } from '@/models/category.models';
import { CreateProductRequest, ProductChangeKind, ProductDetail, ProductFormImage, ProductFormValue, UpdateProductRequest } from '@/models/product.models';
import { ProductService } from '@/services/product.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { IBaseResponse } from '@/shared/models/request-paging.base.models';
import { Component, inject, input, output } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { formatPrice, statusText } from './product.utils';

// Ngăn kéo chi tiết + dialog thêm/sửa mặt hàng, dùng chung cho trang Mặt hàng và trang Khám phá
@Component({
    selector: 'app-product-dialogs',
    imports: [...SharedImports],
    templateUrl: './product-dialogs.html'
})
export class ProductDialogs extends BaseComponent {
    private _productService = inject(ProductService);

    categories = input<IGetCategory[]>([]); // danh sách danh mục do trang truyền vào
    changed = output<ProductChangeKind>(); // báo trang tải lại danh sách sau khi lưu hoặc xoá

    // Quy tắc ảnh: tối đa 5 ảnh, chỉ JPEG/PNG/WEBP, mỗi ảnh tối đa 5 MB
    readonly MAX_IMAGES = 5;
    readonly MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    readonly ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp'];

    // Hàm định dạng dùng trực tiếp trong template
    readonly formatPrice = formatPrice;
    readonly statusText = statusText;

    detailVisible = false; // hiện/ẩn ngăn kéo chi tiết
    detail: ProductDetail | null = null;
    selectedImageIndex = 0; // ảnh đang xem lớn trong ngăn kéo

    formVisible = false; // hiện/ẩn dialog thêm/sửa
    formTitle = '';
    editingId: number | null = null; // id mặt hàng đang sửa, null là đang thêm mới
    formImages: ProductFormImage[] = []; // ảnh đang hiển thị trong form (ảnh cũ + ảnh mới chọn)
    deletedImageIds: number[] = []; // id các ảnh cũ bị gỡ, gửi lên BE khi lưu

    // Khi tạo component: dựng form và câu thông báo lỗi
    override ngOnInit(): void {
        this.buildForm();
    }

    // Khởi tạo form mặt hàng và câu thông báo lỗi tương ứng
    buildForm() {
        this.form = new FormGroup({
            code: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
            name: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
            categoryId: new FormControl<number | null>(null, [Validators.required]),
            price: new FormControl<number | null>(null, [Validators.required, Validators.min(0)]),
            unit: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
            active: new FormControl(true, { nonNullable: true })
        });
        this.ValidationMessages = {
            code: { required: 'Vui lòng nhập mã mặt hàng' },
            name: { required: 'Vui lòng nhập tên mặt hàng' },
            categoryId: { required: 'Vui lòng chọn danh mục' },
            price: { required: 'Vui lòng nhập giá bán', min: 'Giá bán không được âm' },
            unit: { required: 'Vui lòng nhập đơn vị tính' }
        };
    }

    // Trang gọi để mở dialog thêm mới, chọn sẵn danh mục nếu có
    openAdd(categoryId: number | null) {
        this.editingId = null;
        this.formTitle = 'Thêm mặt hàng';
        this.form.reset({ code: '', name: '', categoryId, price: null, unit: '', active: true });
        this.form.get('code')?.enable();
        this.formImages = [];
        this.deletedImageIds = [];
        this.formVisible = true;
    }

    // Trang gọi để xem chi tiết: gọi GET /{id} lấy dữ liệu và link ảnh còn hạn rồi mở ngăn kéo
    openDetail(id: number) {
        this.loading = true;

        this._productService
            .findById(id)
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.detail = { ...res.data, images: [...res.data.images].sort((a, b) => a.sortOrder - b.sortOrder) };
                    this.selectedImageIndex = 0;
                    this.detailVisible = true;
                },
                error: (resErr) => {
                    this.messageHttpError(resErr);
                }
            })
            .add(() => {
                this.loading = false;
            });
    }

    // Chọn ảnh nhỏ để xem lớn trong ngăn kéo
    onSelectImage(index: number) {
        this.selectedImageIndex = index;
    }

    // Lấy tên danh mục theo id từ danh sách trang truyền vào
    categoryName(categoryId: number): string {
        return this.categories().find((c) => c.id === categoryId)?.name ?? '';
    }

    // Bấm "Sửa mặt hàng" trong ngăn kéo: đóng ngăn kéo rồi mở form sửa
    onEditDetail() {
        if (!this.detail) return;
        const detail = this.detail;
        this.detailVisible = false;
        this.openEditForm(detail);
    }

    // Đổ chi tiết mặt hàng vào form, mã hàng chỉ đọc, ảnh cũ xếp theo sortOrder
    openEditForm(detail: ProductDetail) {
        this.editingId = detail.id;
        this.formTitle = 'Sửa mặt hàng';
        this.form.reset({
            code: detail.code,
            name: detail.name,
            categoryId: detail.categoryId,
            price: detail.price,
            unit: detail.unit,
            active: detail.active
        });
        this.form.get('code')?.disable();
        this.formImages = detail.images.map((img) => ({ id: img.id, previewUrl: img.url, payload: null }));
        this.deletedImageIds = [];
        this.formVisible = true;
    }

    // Đọc các file vừa chọn, kiểm tra số lượng/định dạng/dung lượng rồi đổi sang Base64 thêm vào form
    async onFilesSelected(event: Event) {
        const input = event.target as HTMLInputElement;
        const files = Array.from(input.files ?? []);
        input.value = ''; // cho phép chọn lại đúng file vừa chọn

        for (const file of files) {
            if (this.formImages.length >= this.MAX_IMAGES) {
                this.messageWarning(`Mỗi mặt hàng tối đa ${this.MAX_IMAGES} ảnh`);
                break;
            }
            if (!this.ALLOWED_IMAGE_TYPES.includes(file.type)) {
                this.messageWarning(`Ảnh "${file.name}" không hợp lệ, chỉ nhận JPEG, PNG, WEBP`);
                continue;
            }
            if (file.size > this.MAX_IMAGE_SIZE) {
                this.messageWarning(`Ảnh "${file.name}" vượt quá 5 MB`);
                continue;
            }

            try {
                const dataUrl = await this.readFileAsDataUrl(file);
                this.formImages.push({
                    id: null,
                    previewUrl: dataUrl,
                    // BE nhận Base64 thuần, nên cắt bỏ tiền tố "data:...;base64,"
                    payload: { fileName: file.name, contentType: file.type, data: dataUrl.substring(dataUrl.indexOf(',') + 1) }
                });
            } catch {
                this.messageError(`Không đọc được ảnh "${file.name}"`);
            }
        }
    }

    // Đổi file sang chuỗi data URL bằng FileReader.readAsDataURL
    readFileAsDataUrl(file: File): Promise<string> {
        return new Promise((resolve, reject) => {
            const reader = new FileReader();
            reader.onload = () => resolve(reader.result as string);
            reader.onerror = () => reject(reader.error);
            reader.readAsDataURL(file);
        });
    }

    // Gỡ 1 ảnh khỏi form: ảnh cũ thì gom id vào deletedImageIds, ảnh mới thì bỏ luôn
    onRemoveImage(index: number) {
        const img = this.formImages[index];
        if (img.id !== null) {
            this.deletedImageIds.push(img.id);
        }
        this.formImages.splice(index, 1);
    }

    // Lưu form: thêm mới (POST) nếu không có editingId, ngược lại cập nhật (PUT), xong báo trang tải lại
    onSave() {
        if (this.isFormInvalid()) return;

        const value = this.form.getRawValue() as ProductFormValue;
        // Chỉ ảnh mới chọn mới gửi lên, ảnh cũ giữ nguyên trừ ảnh nằm trong deletedImageIds
        const newImages = this.formImages.flatMap((img) => (img.payload ? [img.payload] : []));

        let request$: Observable<IBaseResponse>;
        if (this.editingId === null) {
            const body: CreateProductRequest = {
                code: value.code.trim(),
                name: value.name.trim(),
                categoryId: value.categoryId,
                price: value.price,
                unit: value.unit.trim(),
                images: newImages
            };
            request$ = this._productService.create(body);
        } else {
            const body: UpdateProductRequest = {
                name: value.name.trim(),
                categoryId: value.categoryId,
                price: value.price,
                unit: value.unit.trim(),
                active: value.active,
                images: newImages,
                deletedImageIds: this.deletedImageIds
            };
            request$ = this._productService.update(this.editingId, body);
        }

        const isEdit = this.editingId !== null;
        this.loading = true;

        request$
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, isEdit ? 'Cập nhật mặt hàng thành công' : 'Thêm mặt hàng thành công')) return;
                    this.formVisible = false;
                    this.changed.emit('saved');
                },
                error: (resErr) => {
                    this.messageHttpError(resErr);
                }
            })
            .add(() => {
                this.loading = false;
            });
    }

    // Bấm "Xoá" trong ngăn kéo: hỏi xác nhận rồi mới xoá
    onDeleteDetail() {
        if (!this.detail) return;
        const detail = this.detail;
        this.confirmDelete(
            { header: 'Xác nhận xoá', message: `Bạn có chắc muốn xoá mặt hàng "${detail.name}"?` },
            () => this.deleteProduct(detail.id)
        );
    }

    // Gọi API xoá mặt hàng, BE báo lỗi thì hiện đúng thông báo của BE, thành công thì đóng ngăn kéo và báo trang
    deleteProduct(id: number) {
        this.loading = true;

        this._productService
            .delete(id)
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, 'Xoá mặt hàng thành công')) return;
                    this.detailVisible = false;
                    this.detail = null;
                    this.changed.emit('deleted');
                },
                error: (resErr) => {
                    this.messageHttpError(resErr);
                }
            })
            .add(() => {
                this.loading = false;
            });
    }
}
