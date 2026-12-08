import { PaymentStatusResult } from '@/models/order.models';
import { Utils } from '@/shared/utils';
import { inject, Injectable } from '@angular/core';
import { Subject } from 'rxjs';
import { OrderService } from './order.service';
import { SoundService } from './sound.service';

const POLL_MS = 3000; // hỏi trạng thái mỗi 3 giây
const STORAGE_KEY = 'watching-orders';

export type PaymentUpdate = { orderId: number; code: string; result?: PaymentStatusResult; error?: string };

// Theo dõi các đơn đang chờ chuyển khoản, vẫn chạy khi đã đóng màn QR hoặc chuyển trang
@Injectable({ providedIn: 'root' })
export class PaymentWatchService {
    private _orderService = inject(OrderService);
    private _soundService = inject(SoundService);
    private orders = new Map<number, string>(this.load()); // id đơn -> mã đơn
    private checking = new Set<number>();

    readonly updates = new Subject<PaymentUpdate>();

    constructor() {
        setInterval(() => this.checkAll(), POLL_MS);
    }

    watch(orderId: number, code: string) {
        this.orders.set(orderId, code);
        this.store();
    }

    // Đơn đã thu tiền mặt hoặc đã huỷ thì không cần theo dõi nữa
    unwatch(orderId: number) {
        this.orders.delete(orderId);
        this.store();
    }

    checkAll() {
        if (Utils.isTokenExpired()) return;
        this.orders.forEach((code, orderId) => {
            if (this.checking.has(orderId)) return;
            this.checking.add(orderId);
            this._orderService
                .paymentStatus(orderId)
                .subscribe({
                    next: (res) => {
                        if (!this.orders.has(orderId)) return;
                        if (res.data.orderStatus !== 'PENDING') this.unwatch(orderId);
                        if (res.data.orderStatus === 'PAID') this._soundService.announceReceived(res.data.receivedAmount ?? res.data.amount);
                        this.updates.next({ orderId, code, result: res.data });
                    },
                    error: (resErr) => {
                        if (resErr?.status === 404) this.unwatch(orderId);
                        this.updates.next({ orderId, code, error: resErr?.error?.message || 'Mất kết nối máy chủ' });
                    }
                })
                .add(() => this.checking.delete(orderId));
        });
    }

    // Lưu lại để tải lại trang (F5) vẫn theo dõi tiếp
    load(): [number, string][] {
        try {
            return JSON.parse(Utils.getSessionStorage(STORAGE_KEY) || '[]');
        } catch {
            return [];
        }
    }

    store() {
        Utils.setSessionStorage(STORAGE_KEY, JSON.stringify([...this.orders]));
    }
}
