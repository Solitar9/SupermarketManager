import { IChangePassword, IUpdateProfile, IViewUser } from '@/models/user.models';
import { IBaseResponse, IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({
    providedIn: 'root'
})
export class UserService {
    api = '/api/auth';
    http = inject(HttpClient);

    getMe() {
        return this.http.get<IBaseResponseWithData<IViewUser>>(`${this.api}/me`);
    }

    updateProfile(body: IUpdateProfile) {
        return this.http.put<IBaseResponseWithData<IViewUser>>(`${this.api}/me`, body);
    }

    changePassword(body: IChangePassword) {
        return this.http.put<IBaseResponse>(`${this.api}/me/password`, body);
    }
}
