import { Component, Input, OnInit } from '@angular/core';
import { ProductService } from '../../../core/services/product.service';
import { Product, PriceAlert } from '../../../shared/models/product.model';

@Component({
  selector: 'app-price-alert',
  templateUrl: './price-alert.component.html',
  styleUrls: ['./price-alert.component.css']
})
export class PriceAlertComponent implements OnInit {
  @Input() product!: Product;
  
  email: string = '';
  targetPrice: number = 0;
  loading = false;
  success = false;
  error: string | null = null;

  constructor(private productService: ProductService) {}

  ngOnInit() {
    // Load saved email from localStorage
    const savedEmail = localStorage.getItem('alertEmail');
    if (savedEmail) {
      this.email = savedEmail;
    }
  }

  onSubmit() {
    if (!this.email || !this.targetPrice || this.targetPrice <= 0) {
      this.error = 'Veuillez remplir tous les champs correctement.';
      return;
    }

    this.loading = true;
    this.error = null;
    this.success = false;

    const alert: PriceAlert = {
      email: this.email,
      productId: this.product.id,
      targetPrice: this.targetPrice,
      isActive: true
    };

    this.productService.createPriceAlert(alert).subscribe({
      next: (result) => {
        this.success = true;
        this.loading = false;
        
        // Save email for future use
        localStorage.setItem('alertEmail', this.email);
        
        // Save alert in sessionStorage for this session
        const sessionAlerts = JSON.parse(sessionStorage.getItem('priceAlerts') || '[]');
        sessionAlerts.push(result);
        sessionStorage.setItem('priceAlerts', JSON.stringify(sessionAlerts));

        // Reset form
        this.targetPrice = 0;
      },
      error: (err) => {
        this.error = 'Erreur lors de la création de l\'alerte: ' + err;
        this.loading = false;
        console.error('Error creating price alert:', err);
      }
    });
  }

  getCurrentPrice(): number {
    if (this.product.currentPrice) {
      return this.product.currentPrice;
    }
    // Calculate mock price based on BTU if not provided
    const btu = this.product.caracteristiques?.btu || 12000;
    if (btu <= 9000) return 850;
    if (btu <= 12000) return 1200;
    if (btu <= 18000) return 1650;
    return 2200;
  }
}
