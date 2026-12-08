export type Revenue = {
    period: number; // tháng 1-12 hoặc năm
    revenue: number;
    profit: number;
    orderCount: number;
};

export type ProductMovement = {
    productId: number;
    productCode: string;
    productName: string;
    unit: string;
    imported: number;
    sold: number;
    adjusted: number;
    stockQuantity: number;
};

export type LowStock = {
    productId: number;
    productCode: string;
    productName: string;
    unit: string;
    stockQuantity: number;
};

export type StockLotAlert = {
    productId: number;
    productCode: string;
    productName: string;
    unit: string;
    remainingQuantity: number;
    expiryDate: string | null;
    expired: boolean;
    receivedAt: string;
    discountPercent: number; // đang giảm
    suggestedDiscount: number; // gợi ý
};

export type StockAlerts = {
    lowStock: LowStock[];
    expiring: StockLotAlert[];
    oldStock: StockLotAlert[];
};
