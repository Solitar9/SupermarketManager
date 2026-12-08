import { IGetCategory } from '@/models/category.models';
import { ProductChangeKind, ProductRow } from '@/models/product.models';
import { CategoryService } from '@/services/category.service';
import { ProductService } from '@/services/product.service';
import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { BaseComponent } from '@/shared/components/base/base-component';
import { DataTable } from '@/shared/components/data-table/data-table';
import { CellViewTypes } from '@/shared/constants/data-table.constants';
import { SharedImports } from '@/shared/import.shared';
import { IColumn, ICustomEmit } from '@/shared/models/data-table.models';
import { Component, inject, ViewChild } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { ProductDialogs } from './product-dialogs';
import { stockSeverity, toProductRow } from './product.utils';
import { TblAction } from './tbl-action/tbl-action';
import { TblThumb } from './tbl-thumb';

@Component({
    selector: 'app-product',
    imports: [...SharedImports, DataTable, ProductDialogs, Breadcrumb],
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
        { header: 'STT', cellViewType: CellViewTypes.INDEX, headerContainerStyle: 'width: 5rem', cellStyle: 'text-align:center' },
        { header: 'Ảnh', headerContainerStyle: 'width: 6rem', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: TblThumb },
        { header: 'Mã', field: 'code', headerContainerStyle: 'min-width: 7rem', cellStyle: 'text-align:center' },
        { header: 'Tên mặt hàng', field: 'name', headerContainerStyle: 'min-width: 14rem', cellStyle: 'text-align:center' },
        { header: 'Danh mục', field: 'categoryName', headerContainerStyle: 'min-width: 10rem', cellStyle: 'text-align:center' },
        { header: 'Tag', field: 'tagText', headerContainerStyle: 'min-width: 10rem', cellStyle: 'text-align:center' },
        { header: 'Giá bán', field: 'priceText', headerContainerStyle: 'min-width: 8rem', cellStyle: 'text-align:center' },
        {
            header: 'Tồn kho',
            field: 'stockText',
            headerContainerStyle: 'min-width: 8rem',
            cellViewType: CellViewTypes.STATUS,
            statusSeverityFunction: (row: ProductRow) => stockSeverity(row.stockQuantity)
        },
        { header: 'Trạng thái', field: 'statusText', headerContainerStyle: 'min-width: 10rem', cellStyle: 'text-align:center' },
        { header: 'Thao tác', headerContainerStyle: 'width: 6rem', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: TblAction }
    ];

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    breadcrumbs: MenuItem[] = [{ label: 'Hàng hoá' }, { label: 'Mặt hàng' }];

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

    // Nhận sự kiện từ cột Thao tác: xem chi tiết, cập nhật hoặc xoá
    onCustomComp(event: ICustomEmit<ProductRow>) {
        const row = event.data;
        if (!row) return;

        switch (event.type) {
            case 'view':
                this.dialogs?.openDetail(row.id);
                break;
            case 'update':
                this.dialogs?.openUpdate(row.id);
                break;
            case 'delete':
                this.dialogs?.confirmRemove(row.id, row.name);
                break;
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
