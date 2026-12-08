import { CreateOrderRequest, Order, OrderDetail, OrderPagingRequest, PaymentStatusResult } from '@/models/order.models';
import { IBaseResponsePaging, IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { Utils } from '@/shared/utils';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class OrderService {
    api = '/api/orders';
    http = inject(HttpClient);

    // GET /api/orders: danh sách đơn
    findPaging(query: OrderPagingRequest) {
        return this.http.get<IBaseResponsePaging<Order>>(this.api, { params: Utils.toParams(query) });
    }

    // GET /api/orders/{id}: chi tiết đơn
    findById(id: number) {
        return this.http.get<IBaseResponseWithData<OrderDetail>>(`${this.api}/${id}`);
    }

    // POST /api/orders: tạo đơn chờ thanh toán
    create(body: CreateOrderRequest) {
        return this.http.post<IBaseResponseWithData<OrderDetail>>(this.api, body);
    }

    // POST /api/orders/{id}/pay: thanh toán tiền mặt
    payCash(id: number, receivedAmount: number) {
        return this.http.post<IBaseResponseWithData<OrderDetail>>(`${this.api}/${id}/pay`, { method: 'CASH', receivedAmount });
    }

    // POST /api/orders/{id}/pay: tạo QR chuyển khoản
    createTransfer(id: number) {
        return this.http.post<IBaseResponseWithData<OrderDetail>>(`${this.api}/${id}/pay`, { method: 'SEPAY' });
    }

    // GET /api/orders/{id}/payment-status: tiền đã về chưa
    paymentStatus(id: number) {
        return this.http.get<IBaseResponseWithData<PaymentStatusResult>>(`${this.api}/${id}/payment-status`);
    }

    // GET /api/orders/{id}/invoice: file PDF hoá đơn
    invoice(id: number) {
        return this.http.get(`${this.api}/${id}/invoice`, { responseType: 'blob' });
    }

    // POST /api/orders/{id}/cancel: huỷ đơn chờ thanh toán
    cancel(id: number, reason: string) {
        return this.http.post<IBaseResponseWithData<OrderDetail>>(`${this.api}/${id}/cancel`, { reason });
    }
}
