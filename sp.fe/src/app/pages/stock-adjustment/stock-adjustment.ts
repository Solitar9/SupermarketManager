import { Product } from '@/models/product.models';
import { StockAdjustment } from '@/models/stock.models';
import { ProductService } from '@/services/product.service';
import { StockAdjustmentService } from '@/services/stock-adjustment.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { DataTable } from '@/shared/components/data-table/data-table';
import { CellViewTypes } from '@/shared/constants/data-table.constants';
import { SharedImports } from '@/shared/import.shared';
import { IColumn } from '@/shared/models/data-table.models';
import { Component, inject, ViewChild } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { MenuItem } from 'primeng/api';

type AdjustmentRow = StockAdjustment & { differenceText: string };

@Component({
    selector: 'app-stock-adjustment',
    imports: [...SharedImports, DataTable, Breadcrumb],
    templateUrl: './stock-adjustment.html'
})
export class StockAdjustmentPage extends BaseComponent {
    private _stockAdjustmentService = inject(StockAdjustmentService);
    private _productService = inject(ProductService);

    @ViewChild(DataTable) dataTable?: DataTable;

    keyword = '';
    pageNumber = this.START_PAGE_NUMBER;
    adjustments: AdjustmentRow[] = [];

    formVisible = false;
    saving = false;
    products: (Product & { label: string })[] = [];

    columns: IColumn[] = [
        { header: 'STT', cellViewType: CellViewTypes.INDEX, headerContainerStyle: 'width: 5rem', cellStyle: 'text-align:center' },
        { header: 'Mã hàng', field: 'productCode', cellStyle: 'text-align:center' },
        { header: 'Tên mặt hàng', field: 'productName', headerContainerStyle: 'min-width: 14rem', cellStyle: 'text-align:center' },
        { header: 'Tồn trước', field: 'quantityBefore', cellStyle: 'text-align:right' },
        { header: 'Đếm được', field: 'quantityAfter', cellStyle: 'text-align:right' },
        { header: 'Chênh lệch', field: 'differenceText', cellStyle: 'text-align:right' },
        { header: 'Lý do', field: 'reason', headerContainerStyle: 'min-width: 14rem', cellStyle: 'text-align:center' },
        { header: 'Thời gian', field: 'createdAt', cellViewType: CellViewTypes.DATE, dateFormat: 'dd/MM/yyyy HH:mm', cellStyle: 'text-align:center' },
        { header: 'Người kiểm', field: 'createdByName', cellStyle: 'text-align:center' }
    ];

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    breadcrumbs: MenuItem[] = [{ label: 'Kho' }, { label: 'Kiểm kê' }];

    override ngOnInit(): void {
        this.form = new FormGroup({
            productId: new FormControl<number | null>(null, { validators: [Validators.required] }),
            quantityAfter: new FormControl<number | null>(null, { validators: [Validators.required, Validators.min(0)] }),
            reason: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(255)] })
        });
        this.ValidationMessages = {
            productId: { required: 'Vui lòng chọn mặt hàng' },
            quantityAfter: { required: 'Vui lòng nhập số đếm được', min: 'Số lượng không được âm' },
            reason: { required: 'Vui lòng nhập lý do', pattern: 'Lý do không được để trống', maxlength: 'Lý do tối đa 255 ký tự' }
        };
        this.loadData();
    }

    // Mặt hàng đang chọn trong form, để hiện tồn hiện tại
    get selectedProduct(): Product | undefined {
        return this.products.find((p) => p.id === this.form.value.productId);
    }

    // Tải lịch sử kiểm kê
    loadData() {
        this.loading = true;
        this._stockAdjustmentService
            .findPaging({ pageNumber: this.pageNumber, pageSize: this.MAX_PAGE_SIZE, keyword: this.keyword.trim() })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.adjustments = res.data.items.map((item) => {
                        const difference = item.quantityAfter - item.quantityBefore;
                        return { ...item, differenceText: difference > 0 ? `+${difference}` : `${difference}` };
                    });
                    this.totalRecords = res.data.totalItems;
                },
                error: (resErr) => this.messageHttpError(resErr)
            })
            .add(() => (this.loading = false));
    }

    // Tìm kiếm, quay về trang đầu
    onSearch() {
        if (this.pageNumber > this.START_PAGE_NUMBER && this.dataTable?.paginator) {
            this.dataTable.paginator.changePage(0);
            return;
        }
        this.pageNumber = this.START_PAGE_NUMBER;
        this.loadData();
    }

    onPageChanged(event: { page: number }) {
        this.pageNumber = event.page + 1;
        this.loadData();
    }

    // Mở form, tải mặt hàng kèm tồn mới nhất (cả mặt hàng đã ngừng bán vẫn kiểm kê được)
    onAdd() {
        this.form.reset({ productId: null, quantityAfter: null, reason: '' });
        this._productService.findPaging({ pageNumber: this.START_PAGE_NUMBER, pageSize: -1 }).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.products = res.data.items.map((p) => ({ ...p, label: `${p.code} - ${p.name}` }));
                this.formVisible = true;
            },
            error: (resErr) => this.messageHttpError(resErr)
        });
    }

    onSave() {
        if (this.isFormInvalid()) return;
        const value = this.form.getRawValue();

        this.saving = true;
        this._stockAdjustmentService
            .create({ productId: value.productId, quantityAfter: value.quantityAfter, reason: value.reason.trim() })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, 'Đã cập nhật tồn kho')) return;
                    this.formVisible = false;
                    this.loadData();
                },
                error: (resErr) => this.messageHttpError(resErr)
            })
            .add(() => (this.saving = false));
    }
}
