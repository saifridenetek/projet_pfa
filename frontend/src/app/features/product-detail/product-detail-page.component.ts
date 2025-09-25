import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ProductService } from '../../core/services/product.service';
import { Product } from '../../shared/models/product.model';

@Component({
  selector: 'app-product-detail-page',
  templateUrl: './product-detail-page.component.html',
  styleUrls: ['./product-detail-page.component.css']
})
export class ProductDetailPageComponent implements OnInit {
  product: Product | null = null;
  bestPriceProduct: Product | null = null;
  pricesBySource: {[key: string]: number} = {};
  loading = false;
  error: string | null = null;
  
  // Expose Object.keys to template
  Object = Object;
  
  constructor(
    private route: ActivatedRoute,
    private productService: ProductService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.loadProduct(params['id']);
      }
    });
  }

  loadProduct(id?: number): void {
    const productId = id || this.route.snapshot.params['id'];
    if (!productId) {
      this.error = 'ID de produit manquant';
      return;
    }

    this.loading = true;
    this.error = null;
    
    this.productService.getProductById(Number(productId)).subscribe({
      next: (product) => {
        this.product = product;
        this.loadPricesBySource(Number(productId));
        this.loadBestPriceProduct(Number(productId));
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement du produit: ' + err;
        this.loading = false;
        console.error('Error loading product:', err);
      }
    });
  }

  loadPricesBySource(productId: number): void {
    this.productService.getPricesBySource(productId).subscribe({
      next: (prices) => {
        this.pricesBySource = prices;
      },
      error: (err) => {
        console.error('Error loading prices by source:', err);
      }
    });
  }

  loadBestPriceProduct(productId: number): void {
    this.productService.getBestPriceProduct(productId).subscribe({
      next: (bestProduct) => {
        this.bestPriceProduct = bestProduct;
      },
      error: (err) => {
        console.error('Error loading best price product:', err);
      }
    });
  }

  getAvailabilityText(availability: string): string {
    switch (availability) {
      case 'EN_STOCK': return 'En Stock';
      case 'SUR_COMMANDE': return 'Sur Commande';
      case 'EPUISE': return 'Épuisé';
      default: return 'Inconnu';
    }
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

  getSourceLogo(source: string): string {
    switch (source.toLowerCase()) {
      case 'tunisianet':
        return 'assets/images/tunisianet-logo.png';
      case 'mytek':
        return 'assets/images/mytek-logo.png';
      default:
        return 'assets/images/default-store.png';
    }
  }
}
