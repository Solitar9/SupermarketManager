import { Product } from '@/models/product.models';
import { ImportReceipt, ImportReceiptDetail } from '@/models/stock.models';
import { formatPrice } from '@/pages/product/product.utils';
import { ImportReceiptService } from '@/services/import-receipt.service';
import { ProductService } from '@/services/product.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { DataTable } from '@/shared/components/data-table/data-table';
import { RowAction, RowActions } from '@/shared/components/row-actions/row-actions';
import { CellViewTypes } from '@/shared/constants/data-table.constants';
import { SharedImports } from '@/shared/import.shared';
import { ICustomEmit, IColumn } from '@/shared/models/data-table.models';
import { Utils } from '@/shared/utils';
import { Component, inject, ViewChild } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { TableModule } from 'primeng/table';

type ReceiptRow = ImportReceipt & { totalText: string; actions: RowAction[] };

// Một dòng đang nhập trong form
type ReceiptLine = {
    productId: number | null;
    quantity: number | null;
    importPrice: number | null;
    expiryDate: Date | null;
};

@Component({
    selector: 'app-import-receipt',
    imports: [...SharedImports, DataTable, Breadcrumb, TableModule],
    templateUrl: './import-receipt.html'
})
export class ImportReceiptPage extends BaseComponent {
    private _importReceiptService = inject(ImportReceiptService);
    private _productService = inject(ProductService);

    @ViewChild(DataTable) dataTable?: DataTable;

    readonly formatPrice = formatPrice;
    readonly today = new Date();

    keyword = '';
    fromDate: Date | null = null;
    toDate: Date | null = null;
    pageNumber = this.START_PAGE_NUMBER;
    receipts: ReceiptRow[] = [];

    formVisible = false;
    saving = false;
    products: (Product & { label: string })[] = []; // mặt hàng đang kinh doanh để chọn
    supplierName = '';
    note = '';
    lines: ReceiptLine[] = [];

    detailVisible = false;
    detail: ImportReceiptDetail | null = null;

    columns: IColumn[] = [
        { header: 'STT', cellViewType: CellViewTypes.INDEX, headerContainerStyle: 'width: 5rem', cellStyle: 'text-align:center' },
        { header: 'Mã phiếu', field: 'code', headerContainerStyle: 'min-width: 10rem', cellStyle: 'text-align:center' },
        { header: 'Nhà cung cấp', field: 'supplierName', headerContainerStyle: 'min-width: 14rem', cellStyle: 'text-align:center' },
        { header: 'Tổng tiền', field: 'totalText', headerContainerStyle: 'min-width: 8rem', cellStyle: 'text-align:right' },
        { header: 'Ngày nhập', field: 'createdAt', cellViewType: CellViewTypes.DATE, dateFormat: 'dd/MM/yyyy HH:mm', cellStyle: 'text-align:center' },
        { header: 'Người lập', field: 'createdByName', cellStyle: 'text-align:center' },
        { header: 'Thao tác', field: 'actions', headerContainerStyle: 'width: 6rem', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: RowActions }
    ];

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    breadcrumbs: MenuItem[] = [{ label: 'Kho' }, { label: 'Nhập hàng' }];

    override ngOnInit(): void {
        this.loadData();
    }

    // Tổng tiền phiếu đang nhập
    get total(): number {
        return this.lines.reduce((sum, line) => sum + (line.quantity ?? 0) * (line.importPrice ?? 0), 0);
    }

    // Tải danh sách phiếu theo bộ lọc
    loadData() {
        this.loading = true;
        this._importReceiptService
            .findPaging({
                pageNumber: this.pageNumber,
                pageSize: this.MAX_PAGE_SIZE,
                keyword: this.keyword.trim(),
                fromDate: Utils.toDateParam(this.fromDate),
                toDate: Utils.toDateParam(this.toDate)
            })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.receipts = res.data.items.map((item) => ({
                        ...item,
                        totalText: formatPrice(item.totalAmount),
                        actions: [{ type: 'view', label: 'Xem chi tiết', icon: 'pi pi-eye' }]
                    }));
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

    // Đổi trang: $event.page bắt đầu từ 0
    onPageChanged(event: { page: number }) {
        this.pageNumber = event.page + 1;
        this.loadData();
    }

    // Thao tác trên dòng: xem chi tiết
    onCustomComp(event: ICustomEmit<ReceiptRow>) {
        if (event.type !== 'view') return;
        this._importReceiptService.findById(event.data.id).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.detail = res.data;
                this.detailVisible = true;
            },
            error: (resErr) => this.messageHttpError(resErr)
        });
    }

    // Mở form tạo phiếu với 1 dòng trống
    onAdd() {
        this.supplierName = '';
        this.note = '';
        this.lines = [];
        this.addLine();
        this._productService.findPaging({ pageNumber: this.START_PAGE_NUMBER, pageSize: -1, active: true }).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.products = res.data.items.map((p) => ({ ...p, label: `${p.code} - ${p.name}` }));
                this.formVisible = true;
            },
            error: (resErr) => this.messageHttpError(resErr)
        });
    }

    addLine() {
        this.lines.push({ productId: null, quantity: 1, importPrice: null, expiryDate: null });
    }

    removeLine(index: number) {
        this.lines.splice(index, 1);
    }

    // Kiểm tra form rồi lưu phiếu. Phiếu đã lưu thì không sửa được, nhập sai phải điều chỉnh ở Kiểm kê
    onSave() {
        if (!this.supplierName.trim()) {
            this.messageWarning('Vui lòng nhập nhà cung cấp');
            return;
        }
        if (this.lines.length === 0 || this.lines.some((l) => l.productId === null || !l.quantity || l.importPrice === null)) {
            this.messageWarning('Mỗi dòng cần chọn mặt hàng, số lượng và giá nhập');
            return;
        }
        this.confirmAction({ header: 'Xác nhận nhập kho', message: `Phiếu đã lưu không sửa được. Tổng tiền ${formatPrice(this.total)}. Lưu phiếu?` }, () => this.save());
    }

    save() {
        this.saving = true;
        this._importReceiptService
            .create({
                supplierName: this.supplierName.trim(),
                note: this.note.trim(),
                items: this.lines.map((l) => ({
                    productId: l.productId!,
                    quantity: l.quantity!,
                    importPrice: l.importPrice!,
                    expiryDate: Utils.toDateParam(l.expiryDate) ?? null
                }))
            })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, 'Nhập hàng thành công')) return;
                    this.formVisible = false;
                    this.loadData();
                },
                error: (resErr) => this.messageHttpError(resErr)
            })
            .add(() => (this.saving = false));
    }
}
