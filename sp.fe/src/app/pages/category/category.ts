import { ICreateCategory, IGetCategory } from '@/models/category.models';
import { CategoryService } from '@/services/category.service';
import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { BaseComponent } from '@/shared/components/base/base-component';
import { DataTable } from '@/shared/components/data-table/data-table';
import { CellViewTypes } from '@/shared/constants/data-table.constants';
import { SharedImports } from '@/shared/import.shared';
import { ICustomEmit, IColumn } from '@/shared/models/data-table.models';
import { Component, inject, ViewChild } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { TblAction } from './tbl-action/tbl-action';
import { TblThumb } from '@/pages/product/tbl-thumb';

@Component({
    selector: 'app-category',
    imports: [...SharedImports, DataTable, Breadcrumb],
    templateUrl: './category.html',
    styleUrl: './category.scss'
})
export class Category extends BaseComponent {
    private _categoryService = inject(CategoryService);

    @ViewChild(DataTable) dataTable?: DataTable;

    keyword = '';
    pageNumber = this.START_PAGE_NUMBER;
    categories: IGetCategory[] = [];

    formVisible = false; // hiện/ẩn dialog form thêm/sửa
    formTitle = ''; // tiêu đề dialog theo chế độ thêm hoặc sửa
    editingId: number | null = null; // id danh mục đang sửa, null là đang thêm mới

    columns: IColumn[] = [
        { header: 'STT', cellViewType: CellViewTypes.INDEX, headerContainerStyle: 'width: 6rem', cellStyle: 'text-align:center' },
        { header: 'Ảnh', headerContainerStyle: 'width: 6rem', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: TblThumb },
        { header: 'Tên danh mục', field: 'name', headerContainerStyle: 'min-width: 12rem', cellStyle: 'text-align:center' },
        { header: 'Mô tả', field: 'description', headerContainerStyle: 'min-width: 20rem', cellStyle: 'text-align:center' },
        { header: 'Thao tác', headerContainerStyle: 'width: 6rem', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: TblAction }
    ];

    imagePreview: string | null = null; // ảnh đang hiện trong form
    image: ICreateCategory['image']; // ảnh mới chọn, chưa chọn thì giữ ảnh cũ

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    breadcrumbs: MenuItem[] = [{ label: 'Hàng hoá' }, { label: 'Danh mục' }];

    override ngOnInit(): void {
        this.buildForm();
        this.loadData();
    }

    // Khởi tạo form danh mục và câu thông báo lỗi tương ứng
    buildForm() {
        this.form = new FormGroup({
            name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)] }),
            description: new FormControl('', { nonNullable: true, validators: [Validators.maxLength(255)] })
        });
        this.ValidationMessages = {
            name: { required: 'Vui lòng nhập tên danh mục', pattern: 'Tên danh mục không được để trống', maxlength: 'Tên danh mục tối đa 100 ký tự' },
            description: { maxlength: 'Mô tả tối đa 255 ký tự' }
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
                    // tbl-thumb đọc thumbnailUrl
                    this.categories = res.data.items.map((item) => ({ ...item, thumbnailUrl: item.imageUrl }));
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
        this.image = undefined;
        this.imagePreview = null;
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
        // Danh mục không có mô tả thì BE trả null, phải đổi về chuỗi rỗng để lúc lưu gọi trim() không lỗi
        this.form.reset({ name: row.name, description: row.description ?? '' });
        this.image = undefined;
        this.imagePreview = row.imageUrl ?? null;
        this.formVisible = true;
    }

    // Lưu form: thêm mới nếu không có editingId, ngược lại cập nhật, rồi tải lại danh sách
    onSave() {
        if (this.isFormInvalid()) return;

        const value = this.form.getRawValue();
        const body: ICreateCategory = {
            name: value.name.trim(),
            description: value.description.trim(),
            image: this.image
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

    // Đọc ảnh vừa chọn thành Base64 để gửi cùng form
    onImageSelected(event: Event) {
        const input = event.target as HTMLInputElement;
        const file = input.files?.[0];
        input.value = '';
        if (!file) return;
        if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type) || file.size > 5 * 1024 * 1024) {
            this.messageWarning('Chọn ảnh JPG, PNG hoặc WEBP, tối đa 5 MB');
            return;
        }
        const reader = new FileReader();
        reader.onload = () => {
            const dataUrl = reader.result as string;
            this.imagePreview = dataUrl;
            this.image = { fileName: file.name, contentType: file.type, data: dataUrl.substring(dataUrl.indexOf(',') + 1) };
        };
        reader.onerror = () => this.messageError('Không đọc được ảnh');
        reader.readAsDataURL(file);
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