import { ProductRow } from '@/models/product.models';
import { SharedImports } from '@/shared/import.shared';
import { Component, computed, input } from '@angular/core';

@Component({
    selector: 'tbl-thumb',
    imports: [...SharedImports],
    templateUrl: './tbl-thumb.html'
})
export class TblThumb {
    // 3 input này do app-data-table truyền vào qua ngComponentOutlet
    row = input<ProductRow>();
    rowIndex = input<number>();
    data = input<unknown>();

    // Link ảnh đại diện của dòng, null khi mặt hàng chưa có ảnh hoặc backend chưa trả link
    thumbUrl = computed(() => this.row()?.thumbnailUrl ?? null);
}
