import { Component, Input } from '@angular/core';
import { Product } from '../../../shared/models/product.model';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.css']
})
export class ProductListComponent {
  @Input() products: Product[] = [];
  @Input() loading: boolean = false;

  getAvailabilityText(availability: string): string {
    switch (availability) {
      case 'EN_STOCK': return 'En Stock';
      case 'SUR_COMMANDE': return 'Sur Commande';
      case 'EPUISE': return 'Épuisé';
      default: return 'Inconnu';
    }
  }

  getCoolingModeText(mode: string | undefined): string {
    switch (mode) {
      case 'FROID': return 'Froid';
      case 'CHAUD_FROID': return 'Chaud & Froid';
      default: return 'Non spécifié';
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
}
