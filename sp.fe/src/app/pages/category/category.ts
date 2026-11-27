import { IGetCategory } from '@/models/category.models';
import { CategoryService } from '@/services/category.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { DataTable } from '@/shared/components/data-table/data-table';
import { CellViewTypes } from '@/shared/constants/data-table.constants';
import { SharedImports } from '@/shared/import.shared';
import { ICustomEmit, IColumn } from '@/shared/models/data-table.models';
import { Component, inject, ViewChild } from '@angular/core';
import { TblAction } from './tbl-action';

@Component({
    selector: 'app-category',
    imports: [...SharedImports, DataTable],
    templateUrl: './category.html',
    styleUrl: './category.scss'
})
export class Category extends BaseComponent {
    private _categoryService = inject(CategoryService);

    @ViewChild(DataTable) dataTable?: DataTable;

    keyword = '';
    pageNumber = this.START_PAGE_NUMBER;
    categories: IGetCategory[] = [];

    columns: IColumn[] = [
        { header: 'STT', cellViewType: CellViewTypes.INDEX },
        { header: 'Tên danh mục', field: 'name' },
        { header: 'Mô tả', field: 'description' },
        { header: 'Thao tác', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: TblAction }
    ];

    override ngOnInit(): void {
        this.loadData();
    }

    // Tải danh sách danh mục theo keyword và trang hiện tại
    loadData() {
        this.loading = true;

        this._categoryService
            .findPaging({
                pageNumber: this.pageNumber,
                pageSize: this.MAX_PAGE_SIZE,
                keyword: this.keyword.trim()
            })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.categories = res.data.items;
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

    // Mở form thêm mới (chưa làm form)
    onAdd() {}

    // Đổi trang: $event.page bắt đầu từ 0, pageNumber bắt đầu từ 1
    onPageChanged(event: { page: number }) {
        this.pageNumber = event.page + 1;
        this.loadData();
    }

    // Nhận sự kiện từ cột Thao tác (chưa làm form sửa và chức năng xoá)
    onCustomComp(event: ICustomEmit<IGetCategory>) {
        switch (event.type) {
            case 'update':
                break;
            case 'delete':
                break;
        }
    }
}