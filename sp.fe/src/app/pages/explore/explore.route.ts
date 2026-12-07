import { Routes } from '@angular/router';
import { ExplorePage } from './explore';

// Route cha trong app.routes đã là 'explore' nên path con để trống -> URL /explore
export default [{ path: '', data: { title: 'Khám phá hàng hoá', breadcrumb: 'Khám phá hàng hoá' }, component: ExplorePage }] as Routes;
