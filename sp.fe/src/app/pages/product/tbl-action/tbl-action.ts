import { ProductRow } from '@/models/product.models';
import { TBL_CUSTOM_COMP_EMIT } from '@/shared/components/data-table/data-table';
import { SharedImports } from '@/shared/import.shared';
import { ICustomEmit } from '@/shared/models/data-table.models';
import { Component, inject, input } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { Menu } from 'primeng/menu';

@Component({
    selector: 'tbl-action',
    imports: [...SharedImports, Menu],
    templateUrl: './tbl-action.html'
})
export class TblAction {
    private _emit = inject(TBL_CUSTOM_COMP_EMIT);

    // 3 input này do app-data-table truyền vào qua ngComponentOutlet
    row = input<ProductRow>();
    rowIndex = input<number>();
    data = input<unknown>();

    menuItems: MenuItem[] = [
        { label: 'Xem chi tiết', icon: 'pi pi-eye', command: () => this.send('view') },
        { label: 'Cập nhật', icon: 'pi pi-pencil', command: () => this.send('update') },
        { label: 'Xóa', icon: 'pi pi-trash', command: () => this.send('delete') }
    ];

    // Báo thao tác được chọn của dòng hiện tại lên trang
    send(type: string) {
        this._emit.emit({ type, data: this.row() } as ICustomEmit<ProductRow | undefined>);
    }
}
