import { Breadcrumb } from '@/shared/components/breadcrumb/breadcrumb';
import { SharedImports } from '@/shared/import.shared';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRouteSnapshot, NavigationEnd, Router } from '@angular/router';
import { MenuItem } from 'primeng/api';
import { filter, map, startWith } from 'rxjs';

@Component({
    selector: 'app-page-header',
    standalone: true,
    imports: [...SharedImports, Breadcrumb],
    template: `
        @if (page().title) {
            <div class="mb-4">
                <h1 class="text-2xl font-semibold m-0">{{ page().title }}</h1>
                @if (page().items.length) {
                    <div class="mt-2">
                        <app-breadcrumb [home]="home" [items]="page().items" />
                    </div>
                }
            </div>
        }
    `
})
export class AppPageHeader {
    private router = inject(Router);

    home: MenuItem = { icon: 'pi pi-home', routerLink: '/' };

    // Tiêu đề và breadcrumb của trang, tính lại mỗi khi chuyển trang xong
    page = toSignal(
        this.router.events.pipe(
            filter((event) => event instanceof NavigationEnd),
            startWith(null),
            map(() => this.buildPage())
        ),
        { initialValue: { title: '', items: [] as MenuItem[] } }
    );

    // Duyệt chuỗi route đang kích hoạt để lấy tiêu đề trang và các mục breadcrumb từ data
    private buildPage(): { title: string; items: MenuItem[] } {
        const chain: ActivatedRouteSnapshot[] = [];
        let current: ActivatedRouteSnapshot | null = this.router.routerState.snapshot.root;
        while (current) {
            chain.push(current);
            current = current.firstChild;
        }

        const title =
            [...chain]
                .reverse()
                .map((route) => this.getRouteText(route, 'title') ?? this.getRouteText(route, 'breadcrumb'))
                .find((text) => !!text) ?? '';

        const crumbs: { label: string; url: string; hasPage: boolean }[] = [];
        let url = '';
        for (const route of chain) {
            const path = route.url.map((segment) => segment.path).join('/');
            if (path) url += `/${path}`;

            const label = this.getRouteText(route, 'breadcrumb');
            if (label) {
                crumbs.push({
                    label,
                    url: url || '/',
                    hasPage: !!(route.routeConfig?.component || route.routeConfig?.loadComponent)
                });
            }
        }

        const items: MenuItem[] = crumbs.map((crumb, index) => (index < crumbs.length - 1 && crumb.hasPage ? { label: crumb.label, routerLink: crumb.url } : { label: crumb.label }));

        return { title, items };
    }

    // Lấy chuỗi trong data khai báo trực tiếp ở route, không lấy data kế thừa từ route cha
    private getRouteText(route: ActivatedRouteSnapshot, key: 'title' | 'breadcrumb'): string | undefined {
        const value: unknown = route.routeConfig?.data?.[key];
        return typeof value === 'string' && value ? value : undefined;
    }
}