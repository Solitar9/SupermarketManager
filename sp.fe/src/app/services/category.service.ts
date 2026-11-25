import { HttpClient } from "@angular/common/http";
import { Injectable, inject } from "@angular/core";
import { Router } from "@angular/router";
import { SharedService } from "./shared.service";
import { ICreateCategory, IGetCategory } from "@/models/category.models";
import { IBaseResponseWithData } from "@/shared/models/request-paging.base.models";

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    api = '/api/category';
    http = inject(HttpClient);
    router = inject(Router);
    _sharedService = inject(SharedService);

    create(body: ICreateCategory) {
        return this.http.put<IBaseResponseWithData<IGetCategory>>(`${this.api}`, body);
    }
}