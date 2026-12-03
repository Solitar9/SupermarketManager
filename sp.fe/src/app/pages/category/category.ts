import { ICreateCategory, IGetCategory } from '@/models/category.models';
import { CategoryService } from '@/services/category.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { DataTable } from '@/shared/components/data-table/data-table';
import { CellViewTypes } from '@/shared/constants/data-table.constants';
import { SharedImports } from '@/shared/import.shared';
import { ICustomEmit, IColumn } from '@/shared/models/data-table.models';
import { Component, inject, ViewChild } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { MenuItem } from 'primeng/api';
import { Breadcrumb } from 'primeng/breadcrumb';
import { TblAction } from './tbl-action';

@Component({
    selector: 'app-category',
    imports: [...SharedImports, DataTable, Breadcrumb],
    templateUrl: './category.html',
    styleUrl: './category.scss'
})
export class Category extends BaseComponent {
    private _categoryService = inject(CategoryService);

    @ViewChild(DataTable) dataTable?: DataTable;

    // Mục "Trang chủ" của breadcrumb, bấm vào quay về Dashboard
    breadcrumbHome: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    // Các mục của breadcrumb: trang hiện tại là Danh mục
    breadcrumbItems: MenuItem[] = [{ label: 'Danh mục' }];

    keyword = '';
    pageNumber = this.START_PAGE_NUMBER;
    categories: IGetCategory[] = [];

    formVisible = false; // hiện/ẩn dialog form thêm/sửa
    formTitle = ''; // tiêu đề dialog theo chế độ thêm hoặc sửa
    editingId: number | null = null; // id danh mục đang sửa, null là đang thêm mới

    columns: IColumn[] = [
        { header: 'STT', cellViewType: CellViewTypes.INDEX },
        { header: 'Tên danh mục', field: 'name' },
        { header: 'Mô tả', field: 'description' },
        { header: 'Thao tác', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: TblAction }
    ];

    override ngOnInit(): void {
        this.buildForm();
        this.loadData();
    }

    // Khởi tạo form danh mục và câu thông báo lỗi tương ứng
    buildForm() {
        this.form = new FormGroup({
            name: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
            description: new FormControl('', { nonNullable: true })
        });
        this.ValidationMessages = {
            name: { required: 'Vui lòng nhập tên danh mục' }
        };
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

    // Mở dialog thêm mới với form trống
    onAdd() {
        this.editingId = null;
        this.formTitle = 'Thêm danh mục';
        this.form.reset({ name: '', description: '' });
        this.formVisible = true;
    }

    // Đổi trang: $event.page bắt đầu từ 0, pageNumber bắt đầu từ 1
    onPageChanged(event: { page: number }) {
        this.pageNumber = event.page + 1;
        this.loadData();
    }

    // Nhận sự kiện từ cột Thao tác và chuyển sang xử lý sửa hoặc xoá
    onCustomComp(event: ICustomEmit<IGetCategory>) {
        const row = event.data;
        if (!row) return;

        switch (event.type) {
            case 'update':
                this.openEditForm(row);
                break;
            case 'delete':
                this.onDelete(row);
                break;
        }
    }

    // Mở dialog sửa và đổ dữ liệu dòng đang chọn vào form
    openEditForm(row: IGetCategory) {
        this.editingId = row.id;
        this.formTitle = 'Sửa danh mục';
        this.form.reset({ name: row.name, description: row.description });
        this.formVisible = true;
    }

    // Lưu form: thêm mới nếu không có editingId, ngược lại cập nhật, rồi tải lại danh sách
    onSave() {
        if (this.isFormInvalid()) return;

        const value = this.form.getRawValue();
        const body: ICreateCategory = {
            name: value.name.trim(),
            description: value.description.trim()
        };

        const isEdit = this.editingId !== null;
        const request$ = this.editingId === null ? this._categoryService.create(body) : this._categoryService.update(this.editingId, body);

        this.loading = true;

        request$
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, isEdit ? 'Cập nhật danh mục thành công' : 'Thêm danh mục thành công')) return;
                    this.formVisible = false;
                    this.loadData();
                },
                error: (resErr) => {
                    this.messageHttpError(resErr);
                }
            })
            .add(() => {
                this.loading = false;
            });
    }

    // Hỏi xác nhận trước khi xoá danh mục
    onDelete(row: IGetCategory) {
        this.confirmDelete(
            { header: 'Xác nhận xoá', message: `Bạn có chắc muốn xoá danh mục "${row.name}"?` },
            () => this.deleteCategory(row.id)
        );
    }

    // Gọi API xoá danh mục rồi tải lại danh sách
    deleteCategory(id: number) {
        this.loading = true;

        this._categoryService
            .delete(id)
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, 'Xoá danh mục thành công')) return;

                    // Xoá dòng cuối của trang > 1: lùi về trang trước, sự kiện đổi trang sẽ tự tải lại
                    if (this.categories.length === 1 && this.pageNumber > this.START_PAGE_NUMBER && this.dataTable?.paginator) {
                        this.dataTable.paginator.changePage(this.pageNumber - 2);
                        return;
                    }
                    this.loadData();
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