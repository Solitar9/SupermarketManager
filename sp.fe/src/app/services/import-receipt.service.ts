import { CreateImportReceiptRequest, ImportReceipt, ImportReceiptDetail, ImportReceiptPagingRequest } from '@/models/stock.models';
import { IBaseResponsePaging, IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { Utils } from '@/shared/utils';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ImportReceiptService {
    api = '/api/import-receipts';
    http = inject(HttpClient);

    // GET /api/import-receipts: danh sách phiếu nhập
    findPaging(query: ImportReceiptPagingRequest) {
        return this.http.get<IBaseResponsePaging<ImportReceipt>>(this.api, { params: Utils.toParams(query) });
    }

    // GET /api/import-receipts/{id}: chi tiết phiếu
    findById(id: number) {
        return this.http.get<IBaseResponseWithData<ImportReceiptDetail>>(`${this.api}/${id}`);
    }

    // POST /api/import-receipts: tạo phiếu nhập
    create(body: CreateImportReceiptRequest) {
        return this.http.post<IBaseResponseWithData<ImportReceiptDetail>>(this.api, body);
    }
}
