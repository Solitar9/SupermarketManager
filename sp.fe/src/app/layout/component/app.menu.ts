import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MenuItem } from 'primeng/api';
import { AppMenuitem } from './app.menuitem';

@Component({
    selector: 'app-menu',
    standalone: true,
    imports: [CommonModule, AppMenuitem, RouterModule],
    template: `<ul class="layout-menu">
        @for (item of model; track item.label) {
            @if (!item.separator) {
                <li app-menuitem [item]="item" [root]="true"></li>
            } @else {
                <li class="menu-separator"></li>
            }
        }
    </ul> `,
})
export class AppMenu {
    model: MenuItem[] = [];

    ngOnInit() {
        this.model = [
            {
                label: 'Trang chủ',
                items: [
                    { label: 'Dashboard', icon: 'pi pi-fw pi-home', routerLink: ['/'] },
                    { label: 'Báo cáo thống kê', icon: 'pi pi-fw pi-chart-bar', routerLink: ['/report'] }
                ]
            },
            {
                label: 'Bán hàng',
                items: [
                    { label: 'Bán tại quầy', icon: 'pi pi-fw pi-shopping-cart', routerLink: ['/sale'] },
                    { label: 'Đơn hàng', icon: 'pi pi-fw pi-receipt', routerLink: ['/order'] }
                ]
            },
            {
                label: 'Kho',
                items: [
                    { label: 'Nhập hàng', icon: 'pi pi-fw pi-truck', routerLink: ['/import-receipt'] },
                    { label: 'Kiểm kê', icon: 'pi pi-fw pi-clipboard', routerLink: ['/stock-adjustment'] }
                ]
            },
            {
                label: 'Hàng hoá',
                items: [
                    { label: 'Danh mục', icon: 'pi pi-fw pi-tags', routerLink: ['/category'] },
                    { label: 'Mặt hàng', icon: 'pi pi-fw pi-box', routerLink: ['/product'] },
                    { label: 'Khám phá', icon: 'pi pi-fw pi-compass', routerLink: ['/explore'] }
                ]
            }
        ];
    }
}
