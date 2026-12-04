import { Routes } from '@angular/router';
import { Category } from './category';

// Route cha trong app.routes đã là 'category' nên path con để trống -> URL /category
export default [{ path: '', data: { title: 'Danh mục', breadcrumb: 'Danh mục' }, component: Category }] as Routes;