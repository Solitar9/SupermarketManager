import { ImageRequest } from '@/models/product.models';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { Component, Input, signal } from '@angular/core';

export type NewImage = {
    preview: string;
    request: ImageRequest;
};

// Ảnh mới của một lần mở form, mỗi lần mở tạo đối tượng mới nên ảnh đọc chậm không lọt sang form khác
export class ImageDraft {
    items = signal<NewImage[]>([]);
    reading = signal(0); // số ảnh đang đọc
}

// Giới hạn theo thiết kế và ImageDecoder của backend
const MAX_IMAGES = 5;
const MAX_IMAGE_SIZE = 5 * 1024 * 1024;
const IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp'];

@Component({
    selector: 'app-image-picker',
    imports: [...SharedImports],
    templateUrl: './image-picker.html'
})
export class ImagePicker extends BaseComponent {
    @Input({ required: true }) draft!: ImageDraft;
    @Input() existingCount = 0;

    readonly maxImages = MAX_IMAGES;

    // Số ảnh của mặt hàng sau khi lưu
    imageCount() {
        return this.existingCount + this.draft.items().length;
    }

    // Kiểm tra rồi đọc các ảnh vừa chọn sang Base64
    onFilesSelected(event: Event) {
        const input = event.target as HTMLInputElement;
        const draft = this.draft;

        for (const file of Array.from(input.files ?? [])) {
            if (this.imageCount() + draft.reading() >= MAX_IMAGES) {
                this.messageError(`Mỗi mặt hàng tối đa ${MAX_IMAGES} ảnh`);
                break;
            }
            if (!IMAGE_TYPES.includes(file.type)) {
                this.messageError(`${file.name}: chỉ nhận ảnh JPEG, PNG hoặc WEBP`);
                continue;
            }
            if (file.size === 0 || file.size > MAX_IMAGE_SIZE) {
                this.messageError(`${file.name}: ảnh không được rỗng và không quá 5 MB`);
                continue;
            }
            const reader = new FileReader();
            reader.onload = () => {
                const dataUrl = reader.result as string;
                const request = { fileName: file.name, contentType: file.type, data: dataUrl.split(',')[1] };
                draft.items.update((list) => [...list, { preview: dataUrl, request }]);
            };
            reader.onerror = () => this.messageError(`Không đọc được ảnh ${file.name}`);
            reader.onloadend = () => draft.reading.update((n) => n - 1);
            draft.reading.update((n) => n + 1);
            reader.readAsDataURL(file);
        }
        input.value = ''; // cho phép chọn lại cùng một file
    }

    // Gỡ ảnh mới chọn, chưa gửi lên
    removeNewImage(index: number) {
        this.draft.items.update((list) => list.filter((_, i) => i !== index));
    }
}
