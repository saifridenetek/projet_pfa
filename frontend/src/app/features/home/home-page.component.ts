import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ProductService } from '../../core/services/product.service';
import { Product, ProductFilter } from '../../shared/models/product.model';

@Component({
  selector: 'app-home-page',
  templateUrl: './home-page.component.html',
  styleUrls: ['./home-page.component.css']
})
export class HomePageComponent implements OnInit {
  cheapestProducts: Product[] = [];
  products: Product[] = [];
  loading = false;
  loadingCheapest = false;
  loadingProducts = false;
  error: string | null = null;

  constructor(
    private productService: ProductService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.loadCheapestProducts();
    this.loadAllProducts();
    
    // Handle search query from URL
    this.route.queryParams.subscribe(params => {
      if (params['search']) {
        this.onFiltersChanged({ brand: params['search'] });
      }
    });
  }

  loadCheapestProducts() {
    this.loadingCheapest = true;
    this.productService.getCheapestProducts().subscribe({
      next: (data) => {
        this.cheapestProducts = data;
        this.loadingCheapest = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement des produits les moins chers: ' + err;
        this.loadingCheapest = false;
        console.error('Error loading cheapest products:', err);
      }
    });
  }

  loadAllProducts() {
    this.loadingProducts = true;
    this.productService.getAllProducts().subscribe({
      next: (data) => {
        this.products = data;
        this.loadingProducts = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement des produits: ' + err;
        this.loadingProducts = false;
        console.error('Error loading products:', err);
      }
    });
  }

  onFiltersChanged(filters: ProductFilter) {
    this.loadingProducts = true;
    this.error = null;
    
    if (Object.keys(filters).length === 0) {
      this.loadAllProducts();
    } else {
      this.productService.getFilteredProducts(filters).subscribe({
        next: (data) => {
          this.products = data;
          this.loadingProducts = false;
        },
        error: (err) => {
          this.error = 'Erreur lors du filtrage: ' + err;
          this.loadingProducts = false;
          console.error('Error filtering products:', err);
        }
      });
    }
  }
}
