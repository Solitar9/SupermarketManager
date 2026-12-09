import { Report } from '@/models/report.models';
import { IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { Utils } from '@/shared/utils';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ReportService {
    api = '/api/reports';
    http = inject(HttpClient);

    // GET /api/reports: số liệu trong khoảng ngày
    find(from?: string, to?: string) {
        return this.http.get<IBaseResponseWithData<Report>>(this.api, { params: Utils.toParams({ from, to }) });
    }

    // GET /api/reports/excel: file Excel của cùng khoảng ngày
    excel(from?: string, to?: string) {
        return this.http.get(`${this.api}/excel`, { params: Utils.toParams({ from, to }), responseType: 'blob' });
    }
}
