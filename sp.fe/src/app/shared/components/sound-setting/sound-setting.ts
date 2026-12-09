import { formatPrice } from '@/pages/product/product.utils';
import { PaymentWatchService } from '@/services/payment-watch.service';
import { SoundService } from '@/services/sound.service';
import { BaseComponent } from '@/shared/components/base/base-component';
import { SharedImports } from '@/shared/import.shared';
import { Component, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { PopoverModule } from 'primeng/popover';
import { SliderModule } from 'primeng/slider';
import { ToggleSwitchModule } from 'primeng/toggleswitch';

// Nút loa trên thanh trên cùng: bật tắt, chỉnh âm lượng, và hiện thông báo khi tiền về ở bất kỳ trang nào
@Component({
    selector: 'app-sound-setting',
    imports: [...SharedImports, PopoverModule, SliderModule, ToggleSwitchModule],
    templateUrl: './sound-setting.html'
})
export class SoundSetting extends BaseComponent {
    readonly sound = inject(SoundService);

    constructor() {
        super();
        inject(PaymentWatchService)
            .updates.pipe(takeUntilDestroyed())
            .subscribe(({ code, result }) => {
                if (result?.orderStatus === 'PAID') {
                    this._messageService.add({ severity: 'success', summary: `Đã nhận ${formatPrice(result.receivedAmount ?? result.amount)}`, detail: `Đơn ${code} đã thanh toán`, life: 10000 });
                } else if (result?.orderStatus === 'CANCELLED') {
                    this._messageService.add({ severity: 'warn', summary: `Đơn ${code} đã huỷ`, detail: result.cancelReason ?? '', life: 10000 });
                }
            });
    }

    onTest() {
        this.sound.unlock();
        if (!this.sound.enabled()) {
            this.messageWarning('Loa đang tắt');
            return;
        }
        this.sound.announceReceived(25000);
    }
}
