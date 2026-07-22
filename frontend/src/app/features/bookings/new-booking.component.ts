import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { BookingService } from '../../core/services/booking.service';

@Component({
  selector: 'app-new-booking',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page">
      <div class="page-header">
        <h2>New Booking</h2>
        <a routerLink="/bookings" class="btn-back">← Back</a>
      </div>

      <div class="card">
        <form [formGroup]="form" (ngSubmit)="onSubmit()">
          <div class="form-group">
            <label>Pickup Location</label>
            <input type="text" formControlName="pickupLocation" placeholder="Enter pickup address"/>
          </div>
          <div class="form-group">
            <label>Dropoff Location</label>
            <input type="text" formControlName="dropoffLocation" placeholder="Enter destination address"/>
          </div>
          <div class="row">
            <div class="form-group">
              <label>Pickup Latitude</label>
              <input type="number" formControlName="pickupLatitude" placeholder="e.g. 40.7128" step="any"/>
            </div>
            <div class="form-group">
              <label>Pickup Longitude</label>
              <input type="number" formControlName="pickupLongitude" placeholder="e.g. -74.0060" step="any"/>
            </div>
          </div>
          <div class="row">
            <div class="form-group">
              <label>Dropoff Latitude</label>
              <input type="number" formControlName="dropoffLatitude" placeholder="e.g. 40.7580" step="any"/>
            </div>
            <div class="form-group">
              <label>Dropoff Longitude</label>
              <input type="number" formControlName="dropoffLongitude" placeholder="e.g. -73.9855" step="any"/>
            </div>
          </div>
          <div class="error" *ngIf="error">{{ error }}</div>
          <button type="submit" [disabled]="form.invalid || loading">
            {{ loading ? 'Booking...' : 'Confirm Booking' }}
          </button>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .page { padding: 2rem; max-width: 600px; margin: 0 auto; }
    .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; }
    h2 { margin: 0; color: #1a202c; font-size: 1.75rem; }
    .btn-back { color: #4299e1; text-decoration: none; font-weight: 500; }
    .card { background: white; padding: 2rem; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
    .row { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; }
    .form-group { margin-bottom: 1.25rem; }
    label { display: block; margin-bottom: 0.4rem; font-weight: 500; color: #4a5568; font-size: 0.9rem; }
    input { width: 100%; padding: 0.65rem 0.9rem; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 1rem; box-sizing: border-box; }
    input:focus { outline: none; border-color: #4299e1; }
    button { width: 100%; padding: 0.75rem; background: #4299e1; color: white; border: none; border-radius: 8px; font-size: 1rem; font-weight: 600; cursor: pointer; }
    button:hover:not(:disabled) { background: #3182ce; }
    button:disabled { opacity: 0.6; cursor: not-allowed; }
    .error { color: #e53e3e; font-size: 0.875rem; margin-bottom: 0.75rem; }
  `]
})
export class NewBookingComponent {
  form = this.fb.group({
    pickupLocation: ['', Validators.required],
    dropoffLocation: ['', Validators.required],
    pickupLatitude: [null, Validators.required],
    pickupLongitude: [null, Validators.required],
    dropoffLatitude: [null, Validators.required],
    dropoffLongitude: [null, Validators.required]
  });
  loading = false;
  error = '';

  constructor(private fb: FormBuilder, private bookingService: BookingService, private router: Router) {}

  onSubmit() {
    if (this.form.invalid) return;
    this.loading = true;
    this.error = '';
    this.bookingService.create(this.form.value as any).subscribe({
      next: () => this.router.navigate(['/bookings']),
      error: () => { this.error = 'Failed to create booking. Please try again.'; this.loading = false; }
    });
  }
}
