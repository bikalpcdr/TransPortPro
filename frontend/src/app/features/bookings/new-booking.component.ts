import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { BookingService } from '../../core/services/booking.service';
import { AuthService } from '../../core/services/auth.service';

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

          <h4>Goods Details</h4>
          <div class="form-group">
            <label>Goods Description *</label>
            <input type="text" formControlName="goodsDescription" placeholder="e.g. Electronics, Furniture" />
          </div>
          <div class="row">
            <div class="form-group">
              <label>Category</label>
              <input type="text" formControlName="goodsCategory" placeholder="e.g. Fragile" />
            </div>
            <div class="form-group">
              <label>Weight (kg)</label>
              <input type="number" formControlName="weightKg" placeholder="e.g. 10" step="0.1" />
            </div>
          </div>

          <h4>Pickup Details</h4>
          <div class="form-group">
            <label>Pickup Address *</label>
            <input type="text" formControlName="pickupAddress" placeholder="Enter pickup address" />
          </div>
          <div class="row">
            <div class="form-group">
              <label>Pickup Latitude *</label>
              <input type="number" formControlName="pickupLatitude" placeholder="e.g. 27.7172" step="any" />
            </div>
            <div class="form-group">
              <label>Pickup Longitude *</label>
              <input type="number" formControlName="pickupLongitude" placeholder="e.g. 85.3240" step="any" />
            </div>
          </div>
          <div class="form-group">
            <label>Pickup Contact Name</label>
            <input type="text" formControlName="pickupContactName" placeholder="Contact person at pickup" />
          </div>

          <h4>Drop Details</h4>
          <div class="form-group">
            <label>Drop Address *</label>
            <input type="text" formControlName="dropAddress" placeholder="Enter destination address" />
          </div>
          <div class="row">
            <div class="form-group">
              <label>Drop Latitude *</label>
              <input type="number" formControlName="dropLatitude" placeholder="e.g. 27.7000" step="any" />
            </div>
            <div class="form-group">
              <label>Drop Longitude *</label>
              <input type="number" formControlName="dropLongitude" placeholder="e.g. 85.3000" step="any" />
            </div>
          </div>
          <div class="form-group">
            <label>Drop Contact Name</label>
            <input type="text" formControlName="dropContactName" placeholder="Contact person at drop" />
          </div>

          <div class="row">
            <div class="form-group">
              <label>Priority</label>
              <select formControlName="priority">
                <option value="LOW">Low</option>
                <option value="NORMAL">Normal</option>
                <option value="HIGH">High</option>
                <option value="URGENT">Urgent</option>
              </select>
            </div>
            <div class="form-group">
              <label>Payment Method</label>
              <select formControlName="paymentMethod">
                <option value="CASH">Cash</option>
                <option value="CARD">Card</option>
                <option value="WALLET">Wallet</option>
                <option value="UPI">UPI</option>
              </select>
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
    .page { padding: 2rem; max-width: 650px; margin: 0 auto; }
    .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; }
    h2 { margin: 0; color: #1a202c; font-size: 1.75rem; }
    h4 { color: #2d3748; margin: 1.5rem 0 0.75rem; font-size: 1rem; border-bottom: 1px solid #e2e8f0; padding-bottom: 0.4rem; }
    .btn-back { color: #4299e1; text-decoration: none; font-weight: 500; }
    .card { background: white; padding: 2rem; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
    .row { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; }
    .form-group { margin-bottom: 1rem; }
    label { display: block; margin-bottom: 0.4rem; font-weight: 500; color: #4a5568; font-size: 0.9rem; }
    input, select { width: 100%; padding: 0.65rem 0.9rem; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 1rem; box-sizing: border-box; background: white; }
    input:focus, select:focus { outline: none; border-color: #4299e1; }
    button { width: 100%; padding: 0.75rem; background: #4299e1; color: white; border: none; border-radius: 8px; font-size: 1rem; font-weight: 600; cursor: pointer; margin-top: 1rem; }
    button:hover:not(:disabled) { background: #3182ce; }
    button:disabled { opacity: 0.6; cursor: not-allowed; }
    .error { color: #e53e3e; font-size: 0.875rem; margin-bottom: 0.75rem; }
  `]
})
export class NewBookingComponent {
  form = this.fb.group({
    goodsDescription: ['', Validators.required],
    goodsCategory: [''],
    weightKg: [null],
    pickupAddress: ['', Validators.required],
    pickupLatitude: [null, Validators.required],
    pickupLongitude: [null, Validators.required],
    pickupContactName: [''],
    dropAddress: ['', Validators.required],
    dropLatitude: [null, Validators.required],
    dropLongitude: [null, Validators.required],
    dropContactName: [''],
    priority: ['NORMAL'],
    paymentMethod: ['CASH']
  });
  loading = false;
  error = '';

  constructor(private fb: FormBuilder, private bookingService: BookingService, private auth: AuthService, private router: Router) {}

  onSubmit() {
    if (this.form.invalid) return;
    this.loading = true;
    this.error = '';
    const userId = this.auth.getCurrentUser()!.id;
    this.bookingService.create(userId, this.form.value as any).subscribe({
      next: () => this.router.navigate(['/bookings']),
      error: (err) => { this.error = err.error?.message || 'Failed to create booking.'; this.loading = false; }
    });
  }
}
