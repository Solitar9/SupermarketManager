import { TBL_CUSTOM_COMP_EMIT } from '@/shared/components/data-table/data-table';
import { SharedImports } from '@/shared/import.shared';
import { Component, inject, input } from '@angular/core';

// Ô ảnh đại diện, chưa có link ảnh thì hiện biểu tượng
@Component({
    selector: 'app-image-cell',
    imports: [...SharedImports],
    template: `
        @if (data()) {
            <img [src]="data()" alt="Ảnh mặt hàng" class="w-12 h-12 object-cover rounded-lg" />
        } @else {
            <span class="w-12 h-12 flex items-center justify-center rounded-lg bg-surface-100 dark:bg-surface-800"><i class="pi pi-image"></i></span>
        }
    `
})
export class ImageCell {
    row = input<unknown>();
    rowIndex = input<number>(0);
    data = input<string | null | undefined>();
}

// Nút Sửa và Xóa của bảng danh mục
@Component({
    selector: 'app-edit-delete-cell',
    imports: [...SharedImports],
    template: `
        <p-button icon="pi pi-pencil" severity="info" [rounded]="true" [text]="true" ariaLabel="Sửa" (onClick)="send('edit')" />
        <p-button icon="pi pi-trash" severity="danger" [rounded]="true" [text]="true" ariaLabel="Xóa" (onClick)="send('delete')" />
    `
})
export class EditDeleteCell {
    private emitter = inject(TBL_CUSTOM_COMP_EMIT);
    row = input<unknown>();
    rowIndex = input<number>(0);
    data = input<unknown>();

    // Gửi thao tác của dòng về trang
    send(type: 'edit' | 'delete') {
        this.emitter.emit({ type, data: this.row() });
    }
}

// Nút "số mặt hàng · Xem"
@Component({
    selector: 'app-count-cell',
    imports: [...SharedImports],
    template: `<p-button [label]="data() + ' · Xem'" severity="secondary" [outlined]="true" (onClick)="view()" />`
})
export class CountCell {
    private emitter = inject(TBL_CUSTOM_COMP_EMIT);
    row = input<unknown>();
    rowIndex = input<number>(0);
    data = input<number>(0);

    // Báo trang xem mặt hàng của danh mục này
    view() {
        this.emitter.emit({ type: 'view', data: this.row() });
    }
}
