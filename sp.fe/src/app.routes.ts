import { Routes } from '@angular/router';
import { AppLayout } from './app/layout/component/app.layout';
import { Dashboard } from './app/pages/dashboard/dashboard';
import { Documentation } from './app/pages/documentation/documentation';
import { Landing } from './app/pages/landing/landing';
import { Notfound } from './app/pages/notfound/notfound';
import { authGuard } from '@/shared/guard/auth-guard';

export const appRoutes: Routes = [
    {
        path: '',
        component: AppLayout,
        canActivate: [authGuard],
        children: [
            { path: '', data: { title: 'Dashboard', breadcrumb: 'Dashboard' }, component: Dashboard },
            { path: 'uikit', loadChildren: () => import('./app/pages/uikit/uikit.routes') },
            { path: 'documentation', data: { title: 'Documentation', breadcrumb: 'Documentation' }, component: Documentation },
            { path: 'category', loadChildren: () => import('./app/pages/category/category.route') },
            { path: 'product', loadChildren: () => import('./app/pages/product/product.route') },
            { path: 'explore', loadChildren: () => import('./app/pages/explore/explore.route') },
            { path: 'report', loadChildren: () => import('./app/pages/report/report.route') },
            { path: 'sale', loadChildren: () => import('./app/pages/sale/sale.route') },
            { path: 'order', loadChildren: () => import('./app/pages/order/order.route') },
            { path: 'import-receipt', loadChildren: () => import('./app/pages/import-receipt/import-receipt.route') },
            { path: 'stock-adjustment', loadChildren: () => import('./app/pages/stock-adjustment/stock-adjustment.route') }
        ]
    },
    { path: 'landing', component: Landing },
    { path: 'notfound', component: Notfound },
    { path: 'auth', loadChildren: () => import('./app/pages/auth/auth.routes') },
    { path: '**', redirectTo: '/notfound' }
];