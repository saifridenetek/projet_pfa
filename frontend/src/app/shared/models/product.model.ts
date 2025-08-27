export interface Product {
  id: number;
  source: string;
  productId: string;
  referenceProduit: string;
  url: string;
  description: string;
  disponibilite: 'EN_STOCK' | 'SUR_COMMANDE' | 'EPUISE';
  warrantyYears?: number;
  color?: string;
  mainImageUrl: string;
  scrapingDate: string;
  createdAt: string;
  caracteristiques?: ProductCaracteristiques;
  currentPrice?: number;
}

export interface ProductCaracteristiques {
  id: number;
  referenceProduit: string;
  brand: string;
  btu: number;
  inverter: boolean;
  coolingMode: 'FROID' | 'CHAUD_FROID';
}

export interface PriceHistory {
  id: number;
  productId: number;
  productSource: string;
  priceBeforeDiscount?: number;
  finalPrice: number;
  recordedAt: string;
}

export interface PriceAlert {
  id?: number;
  email: string;
  productId: number;
  targetPrice: number;
  isActive: boolean;
  createdAt?: string;
}

export interface ProductFilter {
  brand?: string;
  btu?: number;
  mode?: string;
  inverter?: boolean;
  availability?: string;
}
