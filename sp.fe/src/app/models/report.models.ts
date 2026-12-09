export type ReportSummary = {
    revenue: number;
    cost: number;
    profit: number;
    orderCount: number;
    cashRevenue: number;
    transferRevenue: number;
    importAmount: number;
    stockValue: number;
};

export type ReportDay = { date: string; orderCount: number; revenue: number; cost: number; profit: number; cashRevenue: number; transferRevenue: number };

export type ReportProduct = { productCode: string; productName: string; categoryName: string; unit: string; quantity: number; revenue: number; cost: number; profit: number };

export type ReportCategory = { categoryName: string; quantity: number; revenue: number; cost: number; profit: number };

export type ReportOrder = { code: string; paidAt: string; paymentMethod: string; quantity: number; revenue: number; profit: number };

export type ReportImport = {
    receiptCode: string;
    importedAt: string;
    supplierName: string;
    productCode: string;
    productName: string;
    unit: string;
    quantity: number;
    importPrice: number;
    amount: number;
    expiryDate: string | null;
};

export type ReportStock = { productCode: string; productName: string; categoryName: string; unit: string; imported: number; sold: number; adjusted: number; stockQuantity: number; stockValue: number };

export type Report = {
    from: string;
    to: string;
    summary: ReportSummary;
    days: ReportDay[];
    products: ReportProduct[];
    categories: ReportCategory[];
    orders: ReportOrder[];
    imports: ReportImport[];
    stocks: ReportStock[];
};
