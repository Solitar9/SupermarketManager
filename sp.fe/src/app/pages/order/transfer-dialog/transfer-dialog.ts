import { OrderDetail, Payment, PaymentStatusResult } from '@/models/order.models';
import { formatPrice } from '@/pages/product/product.utils';
import { OrderService } from '@/services/order.service';
import { PaymentWatchService } from '@/services/payment-watch.service';
import { SoundService } from '@/services/sound.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { Utils } from '@/shared/utils';
import { Component, EventEmitter, inject, OnDestroy, Output } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
    selector: 'app-transfer-dialog',
    imports: [...SharedImports],
    templateUrl: './transfer-dialog.html'
})
export class TransferDialog extends BaseComponent implements OnDestroy {
    private _orderService = inject(OrderService);
    private _watchService = inject(PaymentWatchService);
    private _soundService = inject(SoundService);

    // Báo trang cha tải lại dữ liệu sau khi đóng popup
    @Output() closed = new EventEmitter<void>();

    readonly formatPrice = formatPrice;

    visible = false;
    order: OrderDetail | null = null;
    payment: Payment | null = null;
    result: PaymentStatusResult | null = null;
    remaining = ''; // thời gian còn lại mm:ss
    checkError = '';
    private clock?: ReturnType<typeof setInterval>;

    constructor() {
        super();
        // Việc hỏi trạng thái do PaymentWatchService làm, popup chỉ hiển thị kết quả của đơn đang mở
        this._watchService.updates.pipe(takeUntilDestroyed()).subscribe((update) => {
            if (update.orderId !== this.order?.id) return;
            this.checkError = update.error ?? '';
            if (update.result) this.result = update.result;
            if (this.result && this.result.orderStatus !== 'PENDING') this.stop();
        });
    }

    ngOnDestroy(): void {
        this.stop();
    }

    // Tạo (hoặc lấy lại) QR của đơn rồi bắt đầu theo dõi
    open(orderId: number, onFail = () => {}) {
        this._soundService.unlock();
        this._orderService.createTransfer(orderId).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return onFail();
                this.order = res.data;
                this.payment = res.data.payments.find((p) => p.status === 'PENDING') ?? null;
                this.result = null;
                this.checkError = '';
                this.visible = true;
                this.stop();
                this.tick();
                this.clock = setInterval(() => this.tick(), 1000);
                this._watchService.watch(res.data.id, res.data.code);
            },
            error: (resErr) => {
                this.messageHttpError(resErr);
                onFail();
            }
        });
    }

    tick() {
        const seconds = Math.max(0, Math.floor((new Date(this.payment?.expiredAt ?? 0).getTime() - Date.now()) / 1000));
        this.remaining = `${Math.floor(seconds / 60)}:${`${seconds % 60}`.padStart(2, '0')}`;
    }

    // Tải hoá đơn PDF
    onDownloadInvoice(id: number, code: string) {
        this._orderService.invoice(id).subscribe({
            next: (file) => Utils.downloadFile(file, `hoa-don-${code}.pdf`),
            error: () => this.messageError('Không tải được hoá đơn')
        });
    }

    onCancelOrder() {
        this.confirmAction({ header: 'Huỷ đơn', message: `Huỷ đơn ${this.order?.code}? Nếu khách đã chuyển tiền thì phải hoàn lại bằng tay.` }, () => {
            this._orderService.cancel(this.order!.id, 'Huỷ khi chờ chuyển khoản').subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res, true, 'Đã huỷ đơn')) return;
                    this._watchService.unwatch(this.order!.id);
                    this.visible = false;
                },
                error: (resErr) => this.messageHttpError(resErr)
            });
        });
    }

    // Đóng popup: đơn còn chờ thì vẫn được theo dõi và báo loa khi tiền về
    onHide() {
        this.stop();
        this.closed.emit();
    }

    stop() {
        clearInterval(this.clock);
    }
}
