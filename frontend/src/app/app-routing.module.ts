import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { HomePageComponent } from './features/home/home-page.component';
import { ProductDetailPageComponent } from './features/product-detail/product-detail-page.component';
import { TestConnectionComponent } from './test-connection.component';

const routes: Routes = [
  { path: '', component: HomePageComponent },
  { path: 'product/:id', component: ProductDetailPageComponent },
  { path: 'test', component: TestConnectionComponent },
  // Add more routes as needed (about, contact, etc.)
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
