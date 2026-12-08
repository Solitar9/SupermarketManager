import { TBL_CUSTOM_COMP_EMIT } from '@/shared/components/data-table/data-table';
import { SharedImports } from '@/shared/import.shared';
import { Component, inject, input } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { Menu } from 'primeng/menu';

// Một thao tác của dòng, type được gửi lại cho trang qua onCustomComp
export type RowAction = { type: string; label: string; icon: string };

// Nút bánh răng + menu thao tác dùng chung. Cột khai báo field trỏ tới mảng RowAction của dòng
@Component({
    selector: 'app-row-actions',
    imports: [...SharedImports, Menu],
    template: `<div class="flex items-center justify-center">
        <p-button icon="pi pi-cog" title="Thao tác" (onClick)="open($event, menu)" />
        <p-menu #menu [model]="menuItems" [popup]="true" appendTo="body" />
    </div>`
})
export class RowActions {
    private _emit = inject(TBL_CUSTOM_COMP_EMIT);

    // 3 input này do app-data-table truyền vào qua ngComponentOutlet
    row = input<unknown>();
    rowIndex = input<number>();
    data = input<RowAction[]>();

    menuItems: MenuItem[] = [];

    // Dựng menu theo dòng đang bấm rồi mở
    open(event: Event, menu: Menu) {
        this.menuItems = (this.data() ?? []).map((action) => ({
            label: action.label,
            icon: action.icon,
            command: () => this._emit.emit({ type: action.type, data: this.row() })
        }));
        menu.toggle(event);
    }
}
