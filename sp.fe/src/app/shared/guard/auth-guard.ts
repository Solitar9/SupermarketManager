import { SharedService } from '@/services/shared.service';
import { UserService } from '@/services/user.service';
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { Utils } from '../utils';

export const authGuard: CanActivateFn = async (route, state) => {
    const router = inject(Router);
    const _userService = inject(UserService);
    const _sharedService = inject(SharedService);

    const loginUrl = router.createUrlTree(['auth/login'], {
        queryParams: {
            redirect_uri: state.url
        }
    });

    // Chưa đăng nhập hoặc token đã hết hạn thì về trang đăng nhập, không cần gọi API
    if (Utils.isTokenExpired()) {
        Utils.clearLocalStorage();
        return loginUrl;
    }

    try {
        const res = await firstValueFrom(_userService.getMe());

        _sharedService.setCurrentUser(res.data);
    } catch (error) {
        return loginUrl;
    }

    return true;
};
