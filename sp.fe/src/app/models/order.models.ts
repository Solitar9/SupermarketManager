import { IBaseRequestPaging } from '@/shared/models/request-paging.base.models';

export type OrderStatus = 'PENDING' | 'PAID' | 'CANCELLED';

export type Order = {
    id: number;
    code: string;
    status: OrderStatus;
    paymentMethod: string | null;
    totalAmount: number;
    createdAt: string;
    paidAt: string | null;
    createdByName: string | null;
};

export type OrderItem = {
    id: number;
    productId: number;
    productCode: string;
    productName: string;
    unit: string;
    quantity: number;
    originalPrice: number;
    unitPrice: number;
    totalPrice: number;
};

export type Payment = {
    id: number;
    method: string;
    status: string;
    amount: number;
    receivedAmount: number | null;
    changeAmount: number | null;
    paidAt: string | null;
    qrCode: string | null; // link ảnh QR (chuyển khoản)
    transferContent: string | null;
    expiredAt: string | null;
};

export type PaymentStatusResult = {
    orderStatus: OrderStatus;
    paymentStatus: string | null;
    amount: number;
    receivedAmount: number | null;
    cancelReason: string | null;
};

export type OrderDetail = Order & {
    items: OrderItem[];
    payments: Payment[];
    cancelledAt: string | null;
    cancelReason: string | null;
};

export type OrderPagingRequest = IBaseRequestPaging & {
    status?: string | null;
    fromDate?: string;
    toDate?: string;
};

export type CreateOrderRequest = {
    items: { productId: number; quantity: number }[];
};
