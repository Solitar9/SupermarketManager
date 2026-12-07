import { ProductRow } from '@/models/product.models';
import { IGetCategory } from '@/models/category.models';
import { TBL_CUSTOM_COMP_EMIT } from '@/shared/components/data-table/data-table';
import { SharedImports } from '@/shared/import.shared';
import { ICustomEmit } from '@/shared/models/data-table.models';
import { Component, inject, input } from '@angular/core';

@Component({
    selector: 'tbl-action',
    imports: [...SharedImports],
    templateUrl: './tbl-action.html'
})
export class TblAction {
    private _emit = inject(TBL_CUSTOM_COMP_EMIT);

    // 3 input này do app-data-table truyền vào qua ngComponentOutlet
    row = input<ProductRow>();
    rowIndex = input<number>();
    data = input<unknown>();

    // Phát sự kiện xem chi tiết dòng hiện tại lên trang
    onView() {
        this._emit.emit({ type: 'view', data: this.row() } as ICustomEmit<ProductRow | undefined>);
    row = input<IGetCategory>();
    rowIndex = input<number>();
    data = input<unknown>();

    // Phát sự kiện sửa dòng hiện tại lên trang
    onUpdate() {
        this._emit.emit({ type: 'update', data: this.row() } as ICustomEmit<IGetCategory | undefined>);
    }

    // Phát sự kiện xoá dòng hiện tại lên trang
    onDelete() {
        this._emit.emit({ type: 'delete', data: this.row() } as ICustomEmit<IGetCategory | undefined>);
    }
}
