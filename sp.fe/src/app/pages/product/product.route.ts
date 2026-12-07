import { Routes } from '@angular/router';
import { ProductPage } from './product';

// Route cha trong app.routes đã là 'product' nên path con để trống -> URL /product
export default [{ path: '', data: { title: 'Mặt hàng', breadcrumb: 'Mặt hàng' }, component: ProductPage }] as Routes;
