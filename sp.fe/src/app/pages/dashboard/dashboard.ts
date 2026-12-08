import { LayoutService } from '@/layout/service/layout.service';
import { StockAlerts, StockLotAlert } from '@/models/dashboard.models';
import { Report } from '@/models/report.models';
import { formatPrice } from '@/pages/product/product.utils';
import { DashboardService } from '@/services/dashboard.service';
import { OrderService } from '@/services/order.service';
import { ProductService } from '@/services/product.service';
import { ReportService } from '@/services/report.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { Utils } from '@/shared/utils';
import { formatDate } from '@angular/common';
import { Component, effect, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ChartModule } from 'primeng/chart';
import { TableModule } from 'primeng/table';
import { TabsModule } from 'primeng/tabs';

// Màu biểu đồ, đã kiểm tra phân biệt được với người mù màu ở cả nền sáng và tối
const COLORS = {
    light: { blue: '#2a78d6', green: '#008300', text: '#666666', grid: '#e5e7eb', surface: '#ffffff' },
    dark: { blue: '#3987e5', green: '#008300', text: '#9c9c9c', grid: '#383838', surface: '#18181b' }
};

// Dòng cảnh báo kèm ô phần trăm giảm chủ tiệm đang nhập
type AlertRow = StockLotAlert & { percent: number };

@Component({
    selector: 'app-dashboard',
    imports: [...SharedImports, RouterLink, ChartModule, TableModule, TabsModule],
    templateUrl: './dashboard.html'
})
export class Dashboard extends BaseComponent {
    private _dashboardService = inject(DashboardService);
    private _orderService = inject(OrderService);
    private _productService = inject(ProductService);
    private _reportService = inject(ReportService);
    private _layoutService = inject(LayoutService);

    readonly formatPrice = formatPrice;
    readonly RANGES = [7, 30, 90];

    days = 7; // số ngày đang xem trên biểu đồ
    report: Report | null = null;
    pendingOrders = 0;

    trendChart: any = null;
    categoryChart: any = null;
    productChart: any = null;
    methodChart: any = null;
    barOptions: any = null;
    sideOptions: any = null;
    doughnutOptions: any = null;

    lowStock: StockAlerts['lowStock'] = [];
    expiring: AlertRow[] = [];
    oldStock: AlertRow[] = [];

    constructor() {
        super();
        // Đổi giao diện sáng/tối thì vẽ lại biểu đồ bằng màu tương ứng
        effect(() => this.buildCharts(this._layoutService.isDarkTheme()));
    }

    // Ngày cuối của khoảng đang xem là hôm nay
    get today() {
        return this.report?.days[this.report.days.length - 1] ?? null;
    }

    override ngOnInit(): void {
        this.loadReport(this.days);
        this.loadSummary();
        this.loadAlerts();
    }

    get expiredCount(): number {
        return this.expiring.filter((lot) => lot.expired).length;
    }

    loadReport(days: number) {
        this.days = days;
        const to = new Date();
        const from = new Date(to.getFullYear(), to.getMonth(), to.getDate() - days + 1);
        this._reportService.find(Utils.toDateParam(from), Utils.toDateParam(to)).subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                this.report = res.data;
                this.buildCharts(this._layoutService.isDarkTheme());
            },
            error: (resErr) => this.messageHttpError(resErr)
        });
    }

    loadSummary() {
        this._orderService.findPaging({ pageNumber: 1, pageSize: 1, status: 'PENDING' }).subscribe({
            next: (res) => (this.pendingOrders = res.data.totalItems),
            error: (resErr) => this.messageHttpError(resErr)
        });
    }

    buildCharts(dark: boolean) {
        if (!this.report) return;
        const color = dark ? COLORS.dark : COLORS.light;
        const bar = { borderRadius: 4, maxBarThickness: 24 };
        const compact = new Intl.NumberFormat('vi-VN', { notation: 'compact', maximumFractionDigits: 1 });
        const legend = { position: 'top', align: 'end', labels: { color: color.text, boxWidth: 12, boxHeight: 12 } };
        const tooltip = { callbacks: { label: (item: any) => `${item.dataset.label}: ${formatPrice(item.raw)}` } };
        const money = { beginAtZero: true, ticks: { color: color.text, callback: (value: number) => compact.format(value) }, grid: { color: color.grid }, border: { display: false } };
        const names = { ticks: { color: color.text }, grid: { display: false } };

        // Doanh thu và lãi gộp từng ngày, cùng một trục tiền
        this.trendChart = {
            labels: this.report.days.map((day) => formatDate(day.date, 'dd/MM', 'en-US')),
            datasets: [
                { ...bar, label: 'Doanh thu', backgroundColor: color.blue, data: this.report.days.map((day) => day.revenue) },
                { ...bar, label: 'Lãi gộp', backgroundColor: color.green, data: this.report.days.map((day) => day.profit) }
            ]
        };
        this.barOptions = { maintainAspectRatio: false, interaction: { mode: 'index', intersect: false }, plugins: { legend, tooltip }, scales: { x: names, y: money } };

        const top = this.report.products.slice(0, 5);
        this.categoryChart = { labels: this.report.categories.map((c) => c.categoryName), datasets: [{ ...bar, label: 'Doanh thu', backgroundColor: color.blue, data: this.report.categories.map((c) => c.revenue) }] };
        this.productChart = { labels: top.map((p) => p.productName), datasets: [{ ...bar, label: 'Doanh thu', backgroundColor: color.blue, data: top.map((p) => p.revenue) }] };
        // Cột ngang để đọc được tên dài
        this.sideOptions = { indexAxis: 'y', maintainAspectRatio: false, plugins: { legend: { display: false }, tooltip }, scales: { x: money, y: names } };

        this.methodChart = {
            labels: ['Tiền mặt', 'Chuyển khoản'],
            datasets: [{ data: [this.report.summary.cashRevenue, this.report.summary.transferRevenue], backgroundColor: [color.blue, color.green], borderColor: color.surface, borderWidth: 2 }]
        };
        this.doughnutOptions = { maintainAspectRatio: false, cutout: '60%', plugins: { legend: { ...legend, position: 'bottom', align: 'center' }, tooltip: { callbacks: { label: (item: any) => `${item.label}: ${formatPrice(item.raw)}` } } } };
    }

    loadAlerts() {
        this._dashboardService.stockAlerts().subscribe({
            next: (res) => {
                if (!this.isResponseSucceed(res)) return;
                const toRow = (lot: StockLotAlert) => ({ ...lot, percent: lot.discountPercent || lot.suggestedDiscount });
                this.lowStock = res.data.lowStock;
                this.expiring = res.data.expiring.map(toRow);
                this.oldStock = res.data.oldStock.map(toRow);
            },
            error: (resErr) => this.messageHttpError(resErr)
        });
    }

    // Chủ tiệm duyệt mức giảm (percent = 0 là bỏ giảm). Mức giảm áp cho cả mặt hàng, không riêng lô này
    onDiscount(row: AlertRow, percent: number | null) {
        if (percent === null) {
            this.messageWarning('Vui lòng nhập phần trăm giảm');
            return;
        }
        this._productService.updateDiscount(row.productId, percent).subscribe({
            next: (res) => {
                const message = percent > 0 ? `Đã giảm ${percent}% cho ${row.productName}` : `Đã bỏ giảm giá ${row.productName}`;
                if (!this.isResponseSucceed(res, true, message)) return;
                this.loadAlerts();
            },
            error: (resErr) => this.messageHttpError(resErr)
        });
    }
}
