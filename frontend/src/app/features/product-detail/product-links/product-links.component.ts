import { Component, Input } from '@angular/core';

export interface ProductLink {
  siteName: string;
  url: string;
  currentPrice: number;
  priceBeforeDiscount?: number;
  availability: string;
}

@Component({
  selector: 'app-product-links',
  templateUrl: './product-links.component.html',
  styleUrls: ['./product-links.component.css']
})
export class ProductLinksComponent {
  @Input() productLinks: ProductLink[] = [];
}
