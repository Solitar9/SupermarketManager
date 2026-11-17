import { AuthConstants } from '@/shared/constants/auth.constants';
import { Utils } from '@/shared/utils';
import { HttpErrorResponse, HttpHandlerFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from 'src/environments/environment';

export function authInterceptor(req: HttpRequest<unknown>, next: HttpHandlerFn) {
    const token = Utils.getAccessToken();
    const baseUrl = environment.baseUrl;
    const router = inject(Router);

    // Clone the request to add the authentication header.
    const newReq = req.clone({
        headers: token ? req.headers.append('Authorization', `Bearer ${token}`) : req.headers,
        url: req.url.startsWith('http') ? req.url : `${baseUrl}${req.url}`
    });

    return next(newReq).pipe(
        catchError((error: HttpErrorResponse) => {
            // Token hết hạn / không hợp lệ: xoá token và quay về trang đăng nhập (đang ở trang đăng nhập thì giữ nguyên)
            if (error.status === 401 && !router.url.startsWith('/auth/login')) {
                Utils.setLocalStorage(AuthConstants.STORAGE_AUTH, {});
                router.navigate(['/auth/login'], {
                    queryParams: {
                        redirect_uri: router.url
                    }
                });
            }

            return throwError(() => error);
        })
    );
}
