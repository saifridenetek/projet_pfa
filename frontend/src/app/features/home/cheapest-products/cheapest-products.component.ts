import { Component, Input } from '@angular/core';
import { Product } from '../../../shared/models/product.model';

@Component({
  selector: 'app-cheapest-products',
  templateUrl: './cheapest-products.component.html',
  styleUrls: ['./cheapest-products.component.css']
})
export class CheapestProductsComponent {
  @Input() products: Product[] = [];
  @Input() loading: boolean = false;

  getCurrentPrice(product: Product): string {
    if (product.currentPrice) {
      return product.currentPrice.toString();
    }
    // Calculate mock price based on BTU if not provided
    const btu = product.caracteristiques?.btu || 12000;
    if (btu <= 9000) return '850';
    if (btu <= 12000) return '1200';
    if (btu <= 18000) return '1650';
    return '2200';
  }
}
