import { ProductMovement, Revenue, StockAlerts } from '@/models/dashboard.models';
import { IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { Utils } from '@/shared/utils';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class DashboardService {
    api = '/api/dashboard';
    http = inject(HttpClient);

    // GET /api/dashboard/revenue/monthly: 12 tháng của một năm
    monthlyRevenue(year: number) {
        return this.http.get<IBaseResponseWithData<Revenue[]>>(`${this.api}/revenue/monthly`, { params: { year } });
    }

    // GET /api/dashboard/revenue/yearly: các năm gần đây
    yearlyRevenue() {
        return this.http.get<IBaseResponseWithData<Revenue[]>>(`${this.api}/revenue/yearly`);
    }

    // GET /api/dashboard/product-movement: nhập, bán, điều chỉnh, tồn
    productMovement(from?: string, to?: string) {
        return this.http.get<IBaseResponseWithData<ProductMovement[]>>(`${this.api}/product-movement`, { params: Utils.toParams({ from, to }) });
    }

    // GET /api/dashboard/stock-alerts: cảnh báo kho
    stockAlerts() {
        return this.http.get<IBaseResponseWithData<StockAlerts>>(`${this.api}/stock-alerts`);
    }
}
