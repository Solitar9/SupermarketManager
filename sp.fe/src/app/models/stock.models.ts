import { IBaseRequestPaging } from '@/shared/models/request-paging.base.models';

export type ImportReceipt = {
    id: number;
    code: string;
    supplierName: string;
    note: string | null;
    totalAmount: number;
    createdAt: string;
    createdByName: string | null;
};

export type ImportReceiptItem = {
    id: number;
    productId: number;
    productCode: string;
    productName: string;
    unit: string;
    quantity: number;
    importPrice: number;
    totalPrice: number;
    expiryDate: string | null;
};

export type ImportReceiptDetail = ImportReceipt & { items: ImportReceiptItem[] };

export type ImportReceiptPagingRequest = IBaseRequestPaging & {
    fromDate?: string;
    toDate?: string;
};

export type CreateImportReceiptRequest = {
    supplierName: string;
    note: string;
    items: { productId: number; quantity: number; importPrice: number; expiryDate: string | null }[];
};

export type StockAdjustment = {
    id: number;
    productId: number;
    productCode: string;
    productName: string;
    quantityBefore: number;
    quantityAfter: number;
    reason: string;
    createdAt: string;
    createdByName: string | null;
};

export type CreateStockAdjustmentRequest = {
    productId: number;
    quantityAfter: number;
    reason: string;
};
