import { Component, Input, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { Product } from '../../../shared/models/product.model';
import { ProductService } from '../../../core/services/product.service';

@Component({
  selector: 'app-cheapest-products',
  templateUrl: './cheapest-products.component.html',
  styleUrls: ['./cheapest-products.component.css']
})
export class CheapestProductsComponent implements OnInit, OnChanges {
  @Input() products: Product[] = [];
  @Input() loading: boolean = false;
  
  // Map to store the best price source for each product
  bestPriceSources: Map<number, string> = new Map();

  constructor(private productService: ProductService) {}

  ngOnInit(): void {
    this.loadBestPriceSources();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['products'] && this.products.length > 0) {
      this.loadBestPriceSources();
    }
  }

  private loadBestPriceSources(): void {
    this.products.forEach(product => {
      this.productService.getBestPriceProduct(product.id).subscribe({
        next: (bestPriceProduct) => {
          this.bestPriceSources.set(product.id, bestPriceProduct.source);
        },
        error: (err) => {
          console.error('Error loading best price source for product', product.id, err);
          // Fallback to original source
          this.bestPriceSources.set(product.id, product.source);
        }
      });
    });
  }

  getBestPriceSource(product: Product): string {
    return this.bestPriceSources.get(product.id) || product.source;
  }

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
