import { ApiStatuses } from '@/shared/constants/api.constants';
import { IBaseResponse } from '@/shared/models/request-paging.base.models';
import { HttpErrorResponse } from '@angular/common/http';
import { Directive, inject, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AbstractControl, FormGroup } from '@angular/forms';
import { ActivatedRoute, NavigationEnd, Router } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { DialogService } from 'primeng/dynamicdialog';
import { filter } from 'rxjs';

@Directive()
export abstract class BaseComponent implements OnInit {
    protected router = inject(Router);
    protected _activatedRoute = inject(ActivatedRoute);
    protected _messageService = inject(MessageService);
    protected _dialogService = inject(DialogService);
    protected _confirmationService = inject(ConfirmationService);

    ValidationMessages: Record<string, Record<string, string>> = {};
    MAX_PAGE_SIZE = 10;
    START_PAGE_NUMBER = 1;
    form!: FormGroup;
    loading: boolean = false;
    totalRecords: number = 0; // tổng số bản ghi, gán lại từ totalItems của API

    constructor() {
        this.router.events
            .pipe(
                filter((event) => event instanceof NavigationEnd),
                takeUntilDestroyed()
            )
            .subscribe((event: any) => {
                // Chỉ gọi onRouteActivated khi NavigationEnd đến đúng route của component này
                const activatedUrl = this._activatedRoute.snapshot.pathFromRoot
                    .map((r) => r.url.map((s) => s.path).join('/'))
                    .filter((p) => p)
                    .join('/');

                const currentUrl = event.urlAfterRedirects.split('?')[0].replace(/^\//, '');

                if (activatedUrl && currentUrl.startsWith(activatedUrl)) {
                    this.onRouteActivated();
                }
            });
    }

    ngOnInit(): void {}

    // Override ở child component để reload data khi navigate back về trang
    onRouteActivated(): void {}

    isFormInvalid() {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return true;
        }
        return false;
    }

    getErrorMessage(control: AbstractControl | null, fieldName: string): string | null {
        if (!control || !control.errors || !control.touched) return null;

        const errors = control.errors;
        const messages = this.ValidationMessages[fieldName];

        for (const errorKey of Object.keys(errors)) {
            if (messages[errorKey]) {
                return messages[errorKey];
            }
        }

        return null;
    }

    getError(field: string) {
        return this.getErrorMessage(this.form.get(field), field);
    }

    isResponseSucceed(res: IBaseResponse, isShowErrorMsg = true, successMsg = '') {
        if (res && res.status === ApiStatuses.SUCCESS) {
            if (successMsg) {
                this.messageSuccess(successMsg);
            }
            return true;
        } else {
            if (isShowErrorMsg) {
                this.messageError(res.message || 'Có sự cố xảy ra. Vui lòng thử lại sau.');
            }
            return false;
        }
    }

    messageSuccess(msg: string) {
        this._messageService.add({
            closable: true,
            severity: 'success',
            detail: msg,
            life: 4000
        });
    }

    messageWarning(msg: string) {
        this._messageService.add({
            closable: true,
            severity: 'warn',
            detail: msg,
            life: 4000
        });
    }

    messageError(msg: string) {
        this._messageService.add({
            closable: true,
            severity: 'error',
            detail: msg || 'Có sự cố xảy ra. Vui lòng thử lại sau.',
            life: 4000
        });
    }

    // BE báo lỗi bằng mã HTTP (400, 401, 409, 500...) nên lỗi rơi vào nhánh error của subscribe,
    // câu thông báo của BE nằm ở err.error.message (err.message chỉ là câu mặc định của Angular)
    messageHttpError(err: HttpErrorResponse) {
        this.messageError(err?.error?.message);
    }

    confirmDelete(opt: { header: string; message: string }, acceptCallback = () => {}) {
        this._confirmationService.confirm({
            message: opt.message,
            header: opt.header,
            closable: true,
            closeOnEscape: true,
            icon: 'pi pi-exclamation-triangle',
            rejectButtonProps: {
                label: 'Thoát',
                severity: 'secondary',
                outlined: true
            },
            acceptButtonProps: {
                label: 'Xóa',
                severity: 'danger'
            },
            accept: () => {
                if (acceptCallback) {
                    acceptCallback();
                }
            }
        });
    }

    confirmAction(opt: { header: string; message: string }, acceptCallback = () => {}) {
        this._confirmationService.confirm({
            message: opt.message,
            header: opt.header,
            closable: true,
            closeOnEscape: true,
            rejectButtonProps: {
                label: 'Thoát',
                severity: 'secondary',
                outlined: true
            },
            acceptButtonProps: {
                label: 'Tiếp tục',
                severity: 'primary'
            },
            accept: () => {
                if (acceptCallback) {
                    acceptCallback();
                }
            }
        });
    }
}
