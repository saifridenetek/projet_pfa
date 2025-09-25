import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Product, PriceHistory, PriceAlert, ProductFilter } from '../../shared/models/product.model';

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  constructor(private apiService: ApiService) { }

  getAllProducts(): Observable<Product[]> {
    return this.apiService.get<Product[]>('/products');
  }

  getProductById(id: number): Observable<Product> {
    return this.apiService.get<Product>(`/products/${id}`);
  }

  getCheapestProducts(): Observable<Product[]> {
    return this.apiService.get<Product[]>('/products/cheapest');
  }

  getPriceHistory(productId: number): Observable<PriceHistory[]> {
    return this.apiService.get<PriceHistory[]>(`/products/${productId}/history`);
  }

  getPricesBySource(productId: number): Observable<{[key: string]: number}> {
    return this.apiService.get<{[key: string]: number}>(`/products/${productId}/prices-by-source`);
  }

  getBestPriceProduct(productId: number): Observable<Product> {
    return this.apiService.get<Product>(`/products/${productId}/best-price-product`);
  }

  getFilteredProducts(filter: ProductFilter): Observable<Product[]> {
    const params: any = {};
    if (filter.brand) params.brand = filter.brand;
    if (filter.btu) params.btu = filter.btu;
    if (filter.mode) params.mode = filter.mode;
    if (filter.inverter !== undefined) params.inverter = filter.inverter;
    if (filter.availability) params.availability = filter.availability;
    
    return this.apiService.get<Product[]>('/products/filter', params);
  }

  createPriceAlert(alert: PriceAlert): Observable<PriceAlert> {
    // Transformer le format pour correspondre à ce que le backend attend
    const backendAlert = {
      email: alert.email,
      product: { id: alert.productId },
      targetPrice: alert.targetPrice,
      isActive: alert.isActive
    };
    return this.apiService.post<PriceAlert>('/alerts', backendAlert);
  }

  getAlertsByEmail(email: string): Observable<PriceAlert[]> {
    return this.apiService.get<PriceAlert[]>('/alerts', { email });
  }
}
