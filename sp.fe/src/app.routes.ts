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
            { path: 'category', loadChildren: () => import('./app/pages/category/category.route') }
            // Bỏ comment khi đã có trang (nhớ thêm dấu phẩy sau dòng 'category')
            // { path: 'product', loadChildren: () => import('./app/pages/product/product.route') },
            // { path: 'explore', loadChildren: () => import('./app/pages/explore/explore.route') }
        ]
    },
    { path: 'landing', component: Landing },
    { path: 'notfound', component: Notfound },
    { path: 'auth', loadChildren: () => import('./app/pages/auth/auth.routes') },
    { path: '**', redirectTo: '/notfound' }
];