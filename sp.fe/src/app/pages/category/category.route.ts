import { Routes } from '@angular/router';
import { Category } from './category';

// Route cha trong app.routes đã là 'category' nên path con để trống -> URL /category
export default [{ path: '', data: { breadcrumb: 'Category' }, component: Category }] as Routes;
