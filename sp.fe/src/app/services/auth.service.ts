import { ILogin, ILoginResponse } from '@/models/auth.models';
import { AuthConstants } from '@/shared/constants/auth.constants';
import { IBaseResponseWithData } from '@/shared/models/request-paging.base.models';
import { Utils } from '@/shared/utils';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { concatMap, of } from 'rxjs';
import { SharedService } from './shared.service';

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    api = '/api/auth';
    http = inject(HttpClient);
    router = inject(Router);
    _sharedService = inject(SharedService);

    login(body: ILogin) {
        return this.http.post<IBaseResponseWithData<ILoginResponse>>(`${this.api}/login`, body).pipe(
            concatMap((res) => {
                Utils.setLocalStorage(AuthConstants.STORAGE_AUTH, {
                    accessToken: res.data.accessToken
                });

                const redirect_uri = Utils.getSessionStorage(AuthConstants.REDIRECT_URI_AFTER_LOGIN) || '/';
                Utils.removeSessionStorage(AuthConstants.REDIRECT_URI_AFTER_LOGIN);

                this.router.navigateByUrl(redirect_uri);

                return of(res);
            })
        );
    }

    logout() {
        Utils.clearLocalStorage();
        Utils.clearSessionStorage();
        this._sharedService.clearAll();
        this.router.navigate(['auth/login']);
    }
}
