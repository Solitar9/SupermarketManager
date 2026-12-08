import { IGetCategory } from '@/models/category.models';
import { CreateProductRequest, ProductChangeKind, ProductDetail, ProductFormImage, ProductFormValue, UpdateProductRequest } from '@/models/product.models';
import { ProductService } from '@/services/product.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { IBaseResponse } from '@/shared/models/request-paging.base.models';
import { Component, inject, input, output } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { formatPrice, PRODUCT_TAGS, statusText, stockTagClass, toTags } from './product.utils';

// Popup chi tiết + dialog thêm/sửa mặt hàng, dùng chung cho trang Mặt hàng và trang Khám phá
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
    readonly stockTagClass = stockTagClass;
    readonly toTags = toTags;
    readonly PRODUCT_TAGS = PRODUCT_TAGS;

    detailVisible = false; // hiện/ẩn popup chi tiết
    detail: ProductDetail | null = null;
    selectedImageIndex = 0; // ảnh đang xem lớn trong popup chi tiết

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
            code: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(50)] }),
            name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(200)] }),
            categoryId: new FormControl<number | null>(null, [Validators.required]),
            price: new FormControl<number | null>(null, [Validators.required, Validators.min(1)]),
            unit: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(20)] }),
            tags: new FormControl<string[]>([], { nonNullable: true }),
            active: new FormControl(true, { nonNullable: true })
        });
        this.ValidationMessages = {
            code: { required: 'Vui lòng nhập mã mặt hàng', pattern: 'Mã mặt hàng không được để trống', maxlength: 'Mã mặt hàng tối đa 50 ký tự' },
            name: { required: 'Vui lòng nhập tên mặt hàng', pattern: 'Tên mặt hàng không được để trống', maxlength: 'Tên mặt hàng tối đa 200 ký tự' },
            categoryId: { required: 'Vui lòng chọn danh mục' },
            price: { required: 'Vui lòng nhập giá bán', min: 'Giá bán phải lớn hơn 0' },
            unit: { required: 'Vui lòng nhập đơn vị tính', pattern: 'Đơn vị tính không được để trống', maxlength: 'Đơn vị tính tối đa 20 ký tự' }
        };
    }

    // Trang gọi để mở dialog thêm mới, chọn sẵn danh mục nếu có
    openAdd(categoryId: number | null) {
        this.editingId = null;
        this.formTitle = 'Thêm mặt hàng';
        this.form.reset({ code: '', name: '', categoryId, price: null, unit: '', tags: [], active: true });
        this.form.get('code')?.enable();
        this.formImages = [];
        this.deletedImageIds = [];
        this.formVisible = true;
    }

    // Trang gọi để xem chi tiết: gọi GET /{id} lấy dữ liệu và link ảnh còn hạn rồi mở popup chi tiết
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

    // Trang gọi để cập nhật từ bảng: lấy chi tiết (có link ảnh) rồi mở thẳng form sửa
    openUpdate(id: number) {
        this._productService.findById(id).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.openEditForm({ ...res.data, images: [...res.data.images].sort((a, b) => a.sortOrder - b.sortOrder) });
            },
            error: (resErr) => {
                this.messageHttpError(resErr);
            }
        });
    }

    // Chọn ảnh nhỏ để xem lớn trong popup chi tiết
    onSelectImage(index: number) {
        this.selectedImageIndex = index;
    }

    // Lấy tên danh mục theo id từ danh sách trang truyền vào
    categoryName(categoryId: number): string {
        return this.categories().find((c) => c.id === categoryId)?.name ?? '';
    }

    // Bấm "Cập nhật" trong popup chi tiết: đóng popup chi tiết rồi mở form sửa
    onEditDetail() {
        if (!this.detail) return;
        const detail = this.detail;
        this.detailVisible = false;
        this.openEditForm(detail);
    }

    // Đổ chi tiết mặt hàng vào form, mã hàng chỉ đọc, ảnh cũ xếp theo sortOrder
    openEditForm(detail: ProductDetail) {
        this.editingId = detail.id;
        this.formTitle = 'Cập nhật mặt hàng';
        this.form.reset({
            code: detail.code,
            name: detail.name,
            categoryId: detail.categoryId,
            price: detail.price,
            unit: detail.unit,
            tags: detail.tags,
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
        // Giữ danh sách của form đang mở: đọc ảnh chậm mà mở form khác thì ảnh không lọt sang
        const images = this.formImages;

        for (const file of files) {
            if (images.length >= this.MAX_IMAGES) {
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
                images.push({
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
                tags: value.tags,
                images: newImages
            };
            request$ = this._productService.create(body);
        } else {
            const body: UpdateProductRequest = {
                name: value.name.trim(),
                categoryId: value.categoryId,
                price: value.price,
                unit: value.unit.trim(),
                tags: value.tags,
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

    // Bấm "Xoá" trong popup chi tiết: hỏi xác nhận rồi mới xoá
    onDeleteDetail() {
        if (!this.detail) return;
        this.confirmRemove(this.detail.id, this.detail.name);
    }

    // Hỏi xác nhận rồi xoá, dùng cho popup chi tiết và menu thao tác của bảng
    confirmRemove(id: number, name: string) {
        this.confirmDelete(
            { header: 'Xác nhận xoá', message: `Bạn có chắc muốn xoá mặt hàng "${name}"? Mặt hàng đã có phiếu nhập, đơn hàng hoặc điều chỉnh kho sẽ chuyển sang ngừng kinh doanh.` },
            () => this.deleteProduct(id)
        );
    }

    // Gọi API xoá mặt hàng, BE báo lỗi thì hiện đúng thông báo của BE, thành công thì đóng popup chi tiết và báo trang
    deleteProduct(id: number) {
        this.loading = true;

        this._productService
            .delete(id)
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, 'Đã xoá hoặc ngừng kinh doanh mặt hàng')) return;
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
