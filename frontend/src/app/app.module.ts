
import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { HeaderComponent } from './core/header/header.component';
import { FooterComponent } from './core/footer/footer.component';
import { FilterComponent } from './features/home/filter/filter.component';
import { CheapestProductsComponent } from './features/home/cheapest-products/cheapest-products.component';
import { ProductListComponent } from './features/home/product-list/product-list.component';
import { HomePageComponent } from './features/home/home-page.component';
import { ProductDetailPageComponent } from './features/product-detail/product-detail-page.component';
import { ProductInfoComponent } from './features/product-detail/product-info/product-info.component';
import { ProductLinksComponent } from './features/product-detail/product-links/product-links.component';
import { PriceHistoryComponent } from './features/product-detail/price-history/price-history.component';
import { PriceAlertComponent } from './features/product-detail/price-alert/price-alert.component';
import { TestConnectionComponent } from './test-connection.component';


@NgModule({
  declarations: [
    AppComponent,
    HeaderComponent,
    FooterComponent,
    FilterComponent,
    CheapestProductsComponent,
    ProductListComponent,
    HomePageComponent,
    ProductDetailPageComponent,
    ProductInfoComponent,
    ProductLinksComponent,
    PriceHistoryComponent,
    PriceAlertComponent,
    TestConnectionComponent
  ],
  imports: [
    BrowserModule,
    FormsModule,
    HttpClientModule,
    AppRoutingModule
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
