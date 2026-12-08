import { Report } from '@/models/report.models';
import { formatPrice } from '@/pages/product/product.utils';
import { ReportService } from '@/services/report.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { SharedImports } from '@/shared/import.shared';
import { Utils } from '@/shared/utils';
import { formatDate } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { TabsModule } from 'primeng/tabs';

// kind quyết định cách hiển thị, total là cột được cộng ở dòng tổng
type Column = { field: string; header: string; kind?: 'money' | 'number' | 'date' | 'datetime' | 'method'; total?: boolean };
type Sheet = { key: 'days' | 'products' | 'categories' | 'orders' | 'imports' | 'stocks'; label: string; columns: Column[] };

const text = (field: string, header: string): Column => ({ field, header });
const money = (field: string, header: string, total = true): Column => ({ field, header, kind: 'money', total });
const count = (field: string, header: string): Column => ({ field, header, kind: 'number', total: true });

// Khai báo cột một lần, HTML dùng chung một kiểu bảng cho cả 6 tab
const SHEETS: Sheet[] = [
    {
        key: 'days',
        label: 'Theo ngày',
        columns: [{ field: 'date', header: 'Ngày', kind: 'date' }, count('orderCount', 'Số đơn'), money('revenue', 'Doanh thu'), money('cost', 'Giá vốn'), money('profit', 'Lãi gộp'), money('cashRevenue', 'Tiền mặt'), money('transferRevenue', 'Chuyển khoản')]
    },
    {
        key: 'products',
        label: 'Theo mặt hàng',
        columns: [text('productCode', 'Mã'), text('productName', 'Tên hàng'), text('categoryName', 'Danh mục'), text('unit', 'Đơn vị'), count('quantity', 'Số lượng'), money('revenue', 'Doanh thu'), money('cost', 'Giá vốn'), money('profit', 'Lãi gộp')]
    },
    {
        key: 'categories',
        label: 'Theo danh mục',
        columns: [text('categoryName', 'Danh mục'), count('quantity', 'Số lượng'), money('revenue', 'Doanh thu'), money('cost', 'Giá vốn'), money('profit', 'Lãi gộp')]
    },
    {
        key: 'orders',
        label: 'Đơn hàng',
        columns: [text('code', 'Mã đơn'), { field: 'paidAt', header: 'Thu tiền lúc', kind: 'datetime' }, { field: 'paymentMethod', header: 'Hình thức', kind: 'method' }, count('quantity', 'Số lượng'), money('revenue', 'Thành tiền'), money('profit', 'Lãi gộp')]
    },
    {
        key: 'imports',
        label: 'Nhập hàng',
        columns: [text('receiptCode', 'Số phiếu'), { field: 'importedAt', header: 'Ngày nhập', kind: 'datetime' }, text('supplierName', 'Nhà cung cấp'), text('productName', 'Tên hàng'), count('quantity', 'Số lượng'), money('importPrice', 'Giá nhập', false), money('amount', 'Thành tiền'), { field: 'expiryDate', header: 'Hạn dùng', kind: 'date' }]
    },
    {
        key: 'stocks',
        label: 'Tồn kho',
        columns: [text('productCode', 'Mã'), text('productName', 'Tên hàng'), text('categoryName', 'Danh mục'), count('imported', 'Nhập trong kỳ'), count('sold', 'Bán trong kỳ'), count('adjusted', 'Kiểm kê +/-'), count('stockQuantity', 'Tồn hiện tại'), money('stockValue', 'Giá trị tồn')]
    }
];

@Component({
    selector: 'app-report',
    imports: [...SharedImports, Breadcrumb, TableModule, TabsModule],
    templateUrl: './report.html'
})
export class ReportPage extends BaseComponent {
    private _reportService = inject(ReportService);

    readonly formatPrice = formatPrice;
    readonly SHEETS = SHEETS;
    readonly PRESETS = ['Hôm nay', '7 ngày', 'Tháng này', 'Tháng trước', 'Năm nay'];

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };
    breadcrumbs: MenuItem[] = [{ label: 'Báo cáo thống kê' }];

    preset = 'Tháng này';
    fromDate: Date | null = null;
    toDate: Date | null = null;
    report: Report | null = null;
    tiles: { label: string; value: string | number }[] = [];
    exporting = false;

    override ngOnInit(): void {
        this.applyPreset(this.preset);
    }

    applyPreset(preset: string) {
        const today = new Date();
        const year = today.getFullYear();
        const month = today.getMonth();
        this.preset = preset;
        this.toDate = today;
        if (preset === 'Hôm nay') this.fromDate = today;
        else if (preset === '7 ngày') this.fromDate = new Date(year, month, today.getDate() - 6);
        else if (preset === 'Tháng này') this.fromDate = new Date(year, month, 1);
        else if (preset === 'Năm nay') this.fromDate = new Date(year, 0, 1);
        else {
            this.fromDate = new Date(year, month - 1, 1);
            this.toDate = new Date(year, month, 0);
        }
        this.load();
    }

    load() {
        this.loading = true;
        this._reportService
            .find(Utils.toDateParam(this.fromDate), Utils.toDateParam(this.toDate))
            .subscribe({
                next: (res) => {
                    if (!this.isResponseSucceed(res)) return;
                    this.report = res.data;
                    const summary = res.data.summary;
                    this.tiles = [
                        { label: 'Doanh thu', value: formatPrice(summary.revenue) },
                        { label: 'Lãi gộp', value: formatPrice(summary.profit) },
                        { label: 'Giá vốn hàng bán', value: formatPrice(summary.cost) },
                        { label: 'Số đơn đã thanh toán', value: summary.orderCount },
                        { label: 'Thu tiền mặt', value: formatPrice(summary.cashRevenue) },
                        { label: 'Thu chuyển khoản', value: formatPrice(summary.transferRevenue) },
                        { label: 'Tiền nhập hàng trong kỳ', value: formatPrice(summary.importAmount) },
                        { label: 'Giá trị hàng đang tồn', value: formatPrice(summary.stockValue) }
                    ];
                },
                error: (resErr) => this.messageHttpError(resErr)
            })
            .add(() => (this.loading = false));
    }

    // Xuất đúng khoảng ngày đang xem trên màn hình
    onExport() {
        if (!this.report) return;
        const { from, to } = this.report;
        this.exporting = true;
        this._reportService
            .excel(from, to)
            .subscribe({
                next: (file) => Utils.downloadFile(file, `bao-cao_${from}_${to}.xlsx`),
                error: () => this.messageError('Không xuất được file Excel')
            })
            .add(() => (this.exporting = false));
    }

    // Bảng theo ngày chỉ hiện ngày có đơn cho đỡ dài, file Excel vẫn đủ mọi ngày
    rows(sheet: Sheet): any[] {
        if (!this.report) return [];
        return sheet.key === 'days' ? this.report.days.filter((day) => day.orderCount > 0) : this.report[sheet.key];
    }

    sum(rows: any[], column: Column): string | number {
        const total = rows.reduce((result, row) => result + row[column.field], 0);
        return column.kind === 'money' ? formatPrice(total) : total;
    }

    cell(row: any, column: Column): string {
        const value = row[column.field];
        if (value === null || value === undefined) return '—';
        if (column.kind === 'money') return formatPrice(value);
        if (column.kind === 'date') return formatDate(value, 'dd/MM/yyyy', 'en-US');
        if (column.kind === 'datetime') return formatDate(value, 'dd/MM/yyyy HH:mm', 'en-US');
        if (column.kind === 'method') return value === 'CASH' ? 'Tiền mặt' : 'Chuyển khoản';
        return value;
    }

    isRight(column: Column): boolean {
        return column.kind === 'money' || column.kind === 'number';
    }
}
