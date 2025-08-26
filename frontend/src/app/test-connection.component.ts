import { Component, OnInit } from '@angular/core';
import { ProductService } from './core/services/product.service';

@Component({
  selector: 'app-test-connection',
  template: `
    <div class="container mt-4">
      <div class="card">
        <div class="card-header">
          <h5>Test Backend Connection</h5>
        </div>
        <div class="card-body">
          <button class="btn btn-primary me-2" (click)="testConnection()">Test Products API</button>
          <button class="btn btn-secondary" (click)="testCheapest()">Test Cheapest Products</button>
          
          <div class="mt-3" *ngIf="loading">
            <div class="spinner-border" role="status">
              <span class="visually-hidden">Loading...</span>
            </div>
            <span class="ms-2">Testing connection...</span>
          </div>
          
          <div class="mt-3" *ngIf="result">
            <div class="alert alert-success">
              <strong>Connection Success!</strong>
              <pre>{{ result | json }}</pre>
            </div>
          </div>
          
          <div class="mt-3" *ngIf="error">
            <div class="alert alert-danger">
              <strong>Connection Error:</strong> {{ error }}
            </div>
          </div>
        </div>
      </div>
    </div>
  `
})
export class TestConnectionComponent implements OnInit {
  loading = false;
  result: any = null;
  error: string | null = null;

  constructor(private productService: ProductService) {}

  ngOnInit(): void {}

  testConnection(): void {
    this.loading = true;
    this.result = null;
    this.error = null;

    this.productService.getAllProducts().subscribe({
      next: (data) => {
        this.loading = false;
        this.result = data;
        console.log('Products fetched successfully:', data);
      },
      error: (err) => {
        this.loading = false;
        this.error = err;
        console.error('Error fetching products:', err);
      }
    });
  }

  testCheapest(): void {
    this.loading = true;
    this.result = null;
    this.error = null;

    this.productService.getCheapestProducts().subscribe({
      next: (data) => {
        this.loading = false;
        this.result = data;
        console.log('Cheapest products fetched successfully:', data);
      },
      error: (err) => {
        this.loading = false;
        this.error = err;
        console.error('Error fetching cheapest products:', err);
      }
    });
  }
}
