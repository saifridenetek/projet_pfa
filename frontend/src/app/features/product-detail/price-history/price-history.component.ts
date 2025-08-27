import { Component, Input, OnInit, AfterViewInit, ElementRef, ViewChild } from '@angular/core';
import { ProductService } from '../../../core/services/product.service';
import { PriceHistory } from '../../../shared/models/product.model';
import { Chart, ChartConfiguration, registerables } from 'chart.js';

Chart.register(...registerables);

@Component({
  selector: 'app-price-history',
  templateUrl: './price-history.component.html',
  styleUrls: ['./price-history.component.css']
})
export class PriceHistoryComponent implements OnInit, AfterViewInit {
  @Input() productId!: number;
  @ViewChild('chartCanvas', { static: false }) chartCanvas!: ElementRef<HTMLCanvasElement>;

  priceHistory: PriceHistory[] = [];
  loading = false;
  error: string | null = null;
  chart: Chart | null = null;
  selectedPeriod = '6'; // months
  private viewInitialized = false;

  constructor(private productService: ProductService) {}

  ngOnInit() {
    this.loadPriceHistory();
  }

  ngAfterViewInit() {
    this.viewInitialized = true;
    // Try to create chart if data is already loaded
    if (this.priceHistory.length > 0) {
      setTimeout(() => this.createChart(), 0);
    }
  }

  loadPriceHistory() {
    if (!this.productId) return;

    this.loading = true;
    this.error = null;

    this.productService.getPriceHistory(this.productId).subscribe({
      next: (history) => {
        this.priceHistory = history;
        this.loading = false;
        // Create chart after data is loaded and view is initialized
        if (this.viewInitialized && this.chartCanvas) {
          setTimeout(() => this.createChart(), 0);
        }
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement de l\'historique: ' + err;
        this.loading = false;
        console.error('Error loading price history:', err);
      }
    });
  }

  createChart() {
    // Destroy existing chart if it exists
    if (this.chart) {
      this.chart.destroy();
      this.chart = null;
    }

    // Ensure we have the canvas element and data
    if (!this.chartCanvas || !this.chartCanvas.nativeElement || this.priceHistory.length === 0) {
      console.log('Cannot create chart: canvas or data not ready', {
        canvas: !!this.chartCanvas,
        element: !!this.chartCanvas?.nativeElement,
        dataLength: this.priceHistory.length
      });
      return;
    }

    const ctx = this.chartCanvas.nativeElement.getContext('2d');
    if (!ctx) {
      console.error('Could not get canvas context');
      return;
    }

    // Filter data by selected period
    const filteredData = this.filterDataByPeriod();
    if (filteredData.length === 0) {
      console.log('No data available for selected period');
      return;
    }

    const config: ChartConfiguration = {
      type: 'line',
      data: {
        labels: filteredData.map(item => new Date(item.recordedAt).toLocaleDateString('fr-FR')),
        datasets: [{
          label: 'Prix (TND)',
          data: filteredData.map(item => item.finalPrice),
          borderColor: '#0d6efd',
          backgroundColor: 'rgba(13, 110, 253, 0.1)',
          borderWidth: 2,
          fill: true,
          tension: 0.4
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          title: {
            display: true,
            text: 'Évolution des prix - ' + this.getPeriodText(),
            font: {
              size: 16,
              weight: 'bold'
            }
          },
          legend: {
            display: false
          }
        },
        scales: {
          y: {
            beginAtZero: false,
            ticks: {
              callback: function(value) {
                return value + ' TND';
              }
            }
          },
          x: {
            ticks: {
              maxRotation: 45
            }
          }
        },
        elements: {
          point: {
            radius: 4,
            hoverRadius: 8
          }
        }
      }
    };

    try {
      this.chart = new Chart(ctx, config);
      console.log('Chart created successfully with', filteredData.length, 'data points');
    } catch (error) {
      console.error('Error creating chart:', error);
    }
  }

  filterDataByPeriod(): PriceHistory[] {
    const months = parseInt(this.selectedPeriod);
    const cutoffDate = new Date();
    cutoffDate.setMonth(cutoffDate.getMonth() - months);

    return this.priceHistory.filter(item => 
      new Date(item.recordedAt) >= cutoffDate
    ).sort((a, b) => 
      new Date(a.recordedAt).getTime() - new Date(b.recordedAt).getTime()
    );
  }

  onPeriodChange() {
    this.createChart();
  }

  getPeriodText(): string {
    switch (this.selectedPeriod) {
      case '3': return 'Derniers 3 mois';
      case '6': return 'Derniers 6 mois';
      case '12': return 'Dernière année';
      default: return 'Période sélectionnée';
    }
  }

  getMinPrice(): string {
    if (this.priceHistory.length === 0) return '0';
    const filteredData = this.filterDataByPeriod();
    const minPrice = Math.min(...filteredData.map(item => Number(item.finalPrice)));
    return minPrice.toFixed(0);
  }

  getMaxPrice(): string {
    if (this.priceHistory.length === 0) return '0';
    const filteredData = this.filterDataByPeriod();
    const maxPrice = Math.max(...filteredData.map(item => Number(item.finalPrice)));
    return maxPrice.toFixed(0);
  }

  getAveragePrice(): string {
    if (this.priceHistory.length === 0) return '0';
    const filteredData = this.filterDataByPeriod();
    const avgPrice = filteredData.reduce((sum, item) => sum + Number(item.finalPrice), 0) / filteredData.length;
    return avgPrice.toFixed(0);
  }
}
