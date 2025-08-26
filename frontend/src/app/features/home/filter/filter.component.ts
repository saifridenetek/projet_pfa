import { Component, Output, EventEmitter } from '@angular/core';
import { ProductFilter } from '../../../shared/models/product.model';

@Component({
  selector: 'app-filter',
  templateUrl: './filter.component.html',
  styleUrls: ['./filter.component.css']
})
export class FilterComponent {
  @Output() filtersChanged = new EventEmitter<ProductFilter>();

  filters: ProductFilter = {
    brand: '',
    btu: undefined,
    mode: '',
    inverter: undefined,
    availability: ''
  };

  onSubmit() {
    // Create a clean filter object without empty values
    const cleanFilters: ProductFilter = {};
    
    if (this.filters.brand) cleanFilters.brand = this.filters.brand;
    if (this.filters.btu) cleanFilters.btu = this.filters.btu;
    if (this.filters.mode) cleanFilters.mode = this.filters.mode;
    if (this.filters.inverter !== undefined) cleanFilters.inverter = this.filters.inverter;
    if (this.filters.availability) cleanFilters.availability = this.filters.availability;

    this.filtersChanged.emit(cleanFilters);
  }

  resetFilters() {
    this.filters = {
      brand: '',
      btu: undefined,
      mode: '',
      inverter: undefined,
      availability: ''
    };
    this.filtersChanged.emit({});
  }
}
