import { AppFloatingConfigurator } from '@/layout/component/app.floatingconfigurator';
import { AuthService } from '@/services/auth.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { AuthConstants } from '@/shared/constants/auth.constants';
import { SharedImports } from '@/shared/import.shared';
import { Utils } from '@/shared/utils';
import { Component, inject } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { InputGroupModule } from 'primeng/inputgroup';
import { InputGroupAddonModule } from 'primeng/inputgroupaddon';

@Component({
    selector: 'app-login',
    imports: [...SharedImports, InputGroupModule, InputGroupAddonModule, AppFloatingConfigurator],
    templateUrl: './login.html',
    styleUrl: './login.scss'
})
export class Login extends BaseComponent {
    private _authService = inject(AuthService);

    override form = new FormGroup({
        username: new FormControl('', [Validators.required]),
        password: new FormControl('', [Validators.required])
    });

    override ValidationMessages: Record<string, Record<string, string>> = {
        username: {
            required: 'Vui lòng nhập tên đăng nhập'
        },
        password: {
            required: 'Vui lòng nhập mật khẩu'
        }
    };

    features = [
        { icon: 'pi pi-box', title: 'Mặt hàng & tồn kho', description: 'Quản lý danh mục, mặt hàng, nhập hàng và kiểm kê' },
        { icon: 'pi pi-shopping-cart', title: 'Bán hàng nhanh', description: 'Tạo đơn, thanh toán tiền mặt hoặc quét mã QR' },
        { icon: 'pi pi-chart-line', title: 'Thống kê doanh thu', description: 'Theo dõi doanh thu và biến động hàng hoá' }
    ];

    currentYear = new Date().getFullYear();

    override ngOnInit(): void {
        this._activatedRoute.queryParamMap.subscribe((params) => {
            Utils.setSessionStorage(AuthConstants.REDIRECT_URI_AFTER_LOGIN, params.get('redirect_uri') || '/');
        });
    }

    onSubmit() {
        if (this.isFormInvalid()) return;

        this.loading = true;

        this._authService
            .login({
                username: this.form.value.username!.trim(),
                password: this.form.value.password!
            })
            .subscribe({
                next: (res) => {
                    this.isResponseSucceed(res, true, 'Đăng nhập thành công');
                },
                error: (resErr) => {
                    this.messageError(resErr?.error?.message);
                }
            })
            .add(() => {
                this.loading = false;
            });
    }
}
