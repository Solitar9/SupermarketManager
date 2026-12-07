import { IGetCategory } from '@/models/category.models';
import { ProductChangeKind, ProductRow } from '@/models/product.models';
import { CategoryService } from '@/services/category.service';
import { ProductService } from '@/services/product.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { DataTable } from '@/shared/components/data-table/data-table';
import { CellViewTypes } from '@/shared/constants/data-table.constants';
import { SharedImports } from '@/shared/import.shared';
import { IColumn, ICustomEmit } from '@/shared/models/data-table.models';
import { Component, inject, ViewChild } from '@angular/core';
import { ProductDialogs } from './product-dialogs';
import { stockSeverity, toProductRow } from './product.utils';
import { TblAction } from './tbl-action//tbl-action';
import { TblThumb } from './tbl-thumb';

@Component({
    selector: 'app-product',
    imports: [...SharedImports, DataTable, ProductDialogs],
    templateUrl: './product.html'
})
export class ProductPage extends BaseComponent {
    private _productService = inject(ProductService);
    private _categoryService = inject(CategoryService);

    @ViewChild(DataTable) dataTable?: DataTable;
    @ViewChild(ProductDialogs) dialogs?: ProductDialogs;

    keyword = '';
    pageNumber = this.START_PAGE_NUMBER;
    products: ProductRow[] = [];
    categories: IGetCategory[] = []; // truyền cho form thêm/sửa để chọn danh mục

    columns: IColumn[] = [
        { header: 'Ảnh', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: TblThumb },
        { header: 'Mã', field: 'code' },
        { header: 'Tên mặt hàng', field: 'name', cellClass: 'font-bold' },
        { header: 'Danh mục', field: 'categoryName' },
        { header: 'Giá bán', field: 'priceText', cellStyle: 'text-align:right' },
        {
            header: 'Tồn kho',
            field: 'stockText',
            cellViewType: CellViewTypes.STATUS,
            statusSeverityFunction: (row: ProductRow) => stockSeverity(row.stockQuantity)
        },
        { header: 'Trạng thái', field: 'statusText' },
        { header: 'Thao tác', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: TblAction }
    ];

    // Khi mở trang: tải danh mục (cho form) và danh sách mặt hàng
    override ngOnInit(): void {
        this.loadCategories();
        this.loadData();
    }

    // Tải toàn bộ danh mục (pageSize = -1) cho ô chọn danh mục trong form
    loadCategories() {
        this._categoryService.findPaging({ pageNumber: this.START_PAGE_NUMBER, pageSize: -1 }).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.categories = res.data.items;
            },
            error: (resErr) => {
                this.messageHttpError(resErr);
            }
        });
    }

    // Tải danh sách mặt hàng theo keyword và trang hiện tại
    loadData() {
        this.loading = true;

        this._productService
            .findPaging({
                pageNumber: this.pageNumber,
                pageSize: this.MAX_PAGE_SIZE,
                keyword: this.keyword.trim()
            })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.products = res.data.items.map(toProductRow);
                    this.totalRecords = res.data.totalItems;
                },
                error: (resErr) => {
                    this.messageHttpError(resErr);
                }
            })
            .add(() => {
                this.loading = false;
            });
    }

    // Tìm kiếm theo keyword, quay về trang đầu
    onSearch() {
        // Đang ở trang > 1: đưa paginator về trang 1, sự kiện đổi trang sẽ tự gọi onPageChanged rồi tải lại
        if (this.pageNumber > this.START_PAGE_NUMBER && this.dataTable?.paginator) {
            this.dataTable.paginator.changePage(0);
            return;
        }
        this.pageNumber = this.START_PAGE_NUMBER;
        this.loadData();
    }

    // Đổi trang: $event.page bắt đầu từ 0, pageNumber bắt đầu từ 1
    onPageChanged(event: { page: number }) {
        this.pageNumber = event.page + 1;
        this.loadData();
    }

    // Bấm "Thêm mới": mở dialog thêm mặt hàng, chưa chọn sẵn danh mục
    onAdd() {
        this.dialogs?.openAdd(null);
    }

    // Nhận sự kiện từ cột Thao tác: bấm xem thì mở ngăn kéo chi tiết
    onCustomComp(event: ICustomEmit<ProductRow>) {
        const row = event.data;
        if (!row) return;

        if (event.type === 'view') {
            this.dialogs?.openDetail(row.id);
        }
    }

    // Sau khi lưu hoặc xoá mặt hàng: tải lại danh sách, xoá dòng cuối của trang > 1 thì lùi về trang trước
    onProductChanged(kind: ProductChangeKind) {
        if (kind === 'deleted' && this.products.length === 1 && this.pageNumber > this.START_PAGE_NUMBER && this.dataTable?.paginator) {
            this.dataTable.paginator.changePage(this.pageNumber - 2);
            return;
        }
        this.loadData();
    }
}
