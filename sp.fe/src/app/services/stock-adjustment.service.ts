import { CreateStockAdjustmentRequest, StockAdjustment } from '@/models/stock.models';
import { IBaseRequestPaging, IBaseResponsePaging, IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { Utils } from '@/shared/utils';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class StockAdjustmentService {
    api = '/api/stock-adjustments';
    http = inject(HttpClient);

    // GET /api/stock-adjustments: lịch sử kiểm kê
    findPaging(query: IBaseRequestPaging) {
        return this.http.get<IBaseResponsePaging<StockAdjustment>>(this.api, { params: Utils.toParams(query) });
    }

    // POST /api/stock-adjustments: ghi số đếm thực tế
    create(body: CreateStockAdjustmentRequest) {
        return this.http.post<IBaseResponseWithData<StockAdjustment>>(this.api, body);
    }
}
