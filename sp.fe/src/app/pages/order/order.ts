import { Order, OrderDetail, OrderStatus } from '@/models/order.models';
import { TransferDialog } from '@/pages/order/transfer-dialog/transfer-dialog';
import { formatPrice } from '@/pages/product/product.utils';
import { OrderService } from '@/services/order.service';
import { PaymentWatchService } from '@/services/payment-watch.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { DataTable } from '@/shared/components/data-table/data-table';
import { RowAction, RowActions } from '@/shared/components/row-actions/row-actions';
import { CellViewTypes } from '@/shared/constants/data-table.constants';
import { SharedImports } from '@/shared/import.shared';
import { ICustomEmit, IColumn, TagSeverity } from '@/shared/models/data-table.models';
import { Utils } from '@/shared/utils';
import { Component, inject, ViewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MenuItem } from 'primeng/api';
import { TableModule } from 'primeng/table';

type OrderRow = Order & { totalText: string; statusText: string; actions: RowAction[] };

const STATUSES: Record<OrderStatus, { label: string; severity: TagSeverity }> = {
    PENDING: { label: 'Chờ thanh toán', severity: 'warn' },
    PAID: { label: 'Đã thanh toán', severity: 'success' },
    CANCELLED: { label: 'Đã huỷ', severity: 'secondary' }
};

@Component({
    selector: 'app-order',
    imports: [...SharedImports, DataTable, Breadcrumb, TableModule, TransferDialog],
    templateUrl: './order.html'
})
export class OrderPage extends BaseComponent {
    private _orderService = inject(OrderService);
    private _watchService = inject(PaymentWatchService);

    @ViewChild(DataTable) dataTable?: DataTable;
    @ViewChild(TransferDialog) transferDialog?: TransferDialog;

    readonly formatPrice = formatPrice;
    readonly STATUSES = STATUSES;
    readonly statusOptions = Object.entries(STATUSES).map(([value, status]) => ({ value, label: status.label }));

    keyword = '';
    status: string | null = null;
    fromDate: Date | null = null;
    toDate: Date | null = null;
    pageNumber = this.START_PAGE_NUMBER;
    orders: OrderRow[] = [];

    detail: OrderDetail | null = null;
    detailVisible = false;
    payVisible = false;
    cancelVisible = false;
    receivedAmount: number | null = null;
    cancelReason = '';
    saving = false;

    columns: IColumn[] = [
        { header: 'STT', cellViewType: CellViewTypes.INDEX, headerContainerStyle: 'width: 5rem', cellStyle: 'text-align:center' },
        { header: 'Mã đơn', field: 'code', headerContainerStyle: 'min-width: 10rem', cellStyle: 'text-align:center' },
        { header: 'Tổng tiền', field: 'totalText', cellStyle: 'text-align:right' },
        { header: 'Trạng thái', field: 'statusText', cellViewType: CellViewTypes.STATUS, statusSeverityFunction: (row: OrderRow) => STATUSES[row.status].severity },
        { header: 'Ngày tạo', field: 'createdAt', cellViewType: CellViewTypes.DATE, dateFormat: 'dd/MM/yyyy HH:mm', cellStyle: 'text-align:center' },
        { header: 'Người bán', field: 'createdByName', cellStyle: 'text-align:center' },
        { header: 'Thao tác', field: 'actions', headerContainerStyle: 'width: 6rem', cellViewType: CellViewTypes.CUSTOM_COMP, customComponent: RowActions }
    ];

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    breadcrumbs: MenuItem[] = [{ label: 'Bán hàng' }, { label: 'Đơn hàng' }];

    constructor() {
        super();
        // Tiền chuyển khoản về (hoặc QR quá hạn) thì tải lại để trạng thái trên bảng đúng
        this._watchService.updates.pipe(takeUntilDestroyed()).subscribe(({ result }) => {
            if (result && result.orderStatus !== 'PENDING') this.loadData();
        });
    }

    override ngOnInit(): void {
        this.loadData();
    }

    get change(): number {
        return (this.receivedAmount ?? 0) - (this.detail?.totalAmount ?? 0);
    }

    loadData() {
        this.loading = true;
        this._orderService
            .findPaging({
                pageNumber: this.pageNumber,
                pageSize: this.MAX_PAGE_SIZE,
                keyword: this.keyword.trim(),
                status: this.status,
                fromDate: Utils.toDateParam(this.fromDate),
                toDate: Utils.toDateParam(this.toDate)
            })
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.orders = res.data.items.map((order) => ({
                        ...order,
                        totalText: formatPrice(order.totalAmount),
                        statusText: STATUSES[order.status].label,
                        actions: this.actionsOf(order.status)
                    }));
                    this.totalRecords = res.data.totalItems;
                },
                error: (resErr) => this.messageHttpError(resErr)
            })
            .add(() => (this.loading = false));
    }

    // Chỉ đơn chờ thanh toán mới thu tiền hoặc huỷ được
    actionsOf(status: OrderStatus): RowAction[] {
        const view = { type: 'view', label: 'Xem chi tiết', icon: 'pi pi-eye' };
        if (status !== 'PENDING') return [view];
        return [
            view,
            { type: 'pay', label: 'Thu tiền mặt', icon: 'pi pi-wallet' },
            { type: 'transfer', label: 'Chuyển khoản (QR)', icon: 'pi pi-qrcode' },
            { type: 'cancel', label: 'Huỷ đơn', icon: 'pi pi-times' }
        ];
    }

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

    // Lấy chi tiết đơn rồi mở đúng popup theo thao tác
    onCustomComp(event: ICustomEmit<OrderRow>) {
        if (event.type === 'transfer') {
            this.transferDialog?.open(event.data.id);
            return;
        }
        this._orderService.findById(event.data.id).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.detail = res.data;
                this.receivedAmount = null;
                this.cancelReason = '';
                this.detailVisible = event.type === 'view';
                this.payVisible = event.type === 'pay';
                this.cancelVisible = event.type === 'cancel';
            },
            error: (resErr) => this.messageHttpError(resErr)
        });
    }

    // Tải hoá đơn PDF
    onDownloadInvoice(id: number, code: string) {
        this._orderService.invoice(id).subscribe({
            next: (file) => Utils.downloadFile(file, `hoa-don-${code}.pdf`),
            error: () => this.messageError('Không tải được hoá đơn')
        });
    }

    onPay() {
        if (!this.detail || this.receivedAmount === null || this.change < 0) {
            this.messageWarning('Tiền khách đưa chưa đủ');
            return;
        }
        const change = this.change;
        this.saving = true;
        this._orderService
            .payCash(this.detail.id, this.receivedAmount)
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, `Thanh toán thành công, tiền thối ${formatPrice(change)}`)) return;
                    this._watchService.unwatch(res.data.id);
                    this.payVisible = false;
                    this.loadData();
                },
                error: (resErr) => this.messageHttpError(resErr)
            })
            .add(() => (this.saving = false));
    }

    onCancelOrder() {
        if (!this.detail) return;
        this.saving = true;
        this._orderService
            .cancel(this.detail.id, this.cancelReason.trim())
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, 'Đã huỷ đơn')) return;
                    this._watchService.unwatch(res.data.id);
                    this.cancelVisible = false;
                    this.loadData();
                },
                error: (resErr) => this.messageHttpError(resErr)
            })
            .add(() => (this.saving = false));
    }
}
