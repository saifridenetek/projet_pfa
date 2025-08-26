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

  constructor(private productService: ProductService) {}

  ngOnInit() {
    this.loadPriceHistory();
  }

  ngAfterViewInit() {
    if (this.priceHistory.length > 0) {
      this.createChart();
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
        if (this.chartCanvas) {
          this.createChart();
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
    if (this.chart) {
      this.chart.destroy();
    }

    if (!this.chartCanvas || this.priceHistory.length === 0) return;

    const ctx = this.chartCanvas.nativeElement.getContext('2d');
    if (!ctx) return;

    // Filter data by selected period
    const filteredData = this.filterDataByPeriod();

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

    this.chart = new Chart(ctx, config);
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
