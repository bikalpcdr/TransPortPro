import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TrackingService, TrackingData } from '../../core/services/tracking.service';
import { interval, Subscription, switchMap } from 'rxjs';

@Component({
  selector: 'app-tracking',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page">
      <div class="page-header">
        <h2>Live Tracking</h2>
        <a routerLink="/dashboard" class="btn-back">← Dashboard</a>
      </div>

      <div *ngIf="!bookingId" class="card empty">
        <p>No active booking to track.</p>
        <a routerLink="/bookings" class="btn-primary">Go to Bookings</a>
      </div>

      <div *ngIf="bookingId" class="card">
        <div class="tracking-info">
          <div class="info-row">
            <span class="label">Booking ID</span>
            <span class="value">#{{ bookingId }}</span>
          </div>
          <div *ngIf="tracking" class="info-row">
            <span class="label">Driver ID</span>
            <span class="value">#{{ tracking.driverId }}</span>
          </div>
          <div *ngIf="tracking" class="info-row">
            <span class="label">Location</span>
            <span class="value">{{ tracking.latitude | number:'1.4-4' }}
              , {{ tracking.longitude | number:'1.4-4' }}</span>
          </div>
          <div *ngIf="tracking" class="info-row">
            <span class="label">Last Updated</span>
            <span class="value">{{ tracking.timestamp | date:'medium' }}</span>
          </div>
        </div>

        <div class="map-placeholder">
          <div class="map-content">
            <div class="pin" *ngIf="tracking">📍</div>
            <p *ngIf="tracking">Driver at {{ tracking.latitude | number:'1.4-4' }}
              , {{ tracking.longitude | number:'1.4-4' }}</p>
            <p *ngIf="!tracking && !error">Fetching driver location...</p>
            <p *ngIf="error" class="error-text">{{ error }}</p>
          </div>
        </div>

        <div class="refresh-info">
          <span class="dot" [class.active]="tracking"></span>
          {{ tracking ? 'Live tracking active — refreshes every 5s' : 'Connecting...' }}
        </div>
      </div>
    </div>
  `,
  styles: [`
    .page {
      padding: 2rem;
      max-width: 700px;
      margin: 0 auto;
    }

    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 2rem;
    }

    h2 {
      margin: 0;
      color: #1a202c;
      font-size: 1.75rem;
    }

    .btn-back {
      color: #4299e1;
      text-decoration: none;
      font-weight: 500;
    }

    .btn-primary {
      padding: 0.65rem 1.25rem;
      background: #4299e1;
      color: white;
      border-radius: 8px;
      text-decoration: none;
      font-weight: 600;
    }

    .card {
      background: white;
      padding: 2rem;
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    }

    .card.empty {
      text-align: center;
      padding: 3rem;
    }

    .tracking-info {
      margin-bottom: 1.5rem;
    }

    .info-row {
      display: flex;
      justify-content: space-between;
      padding: 0.6rem 0;
      border-bottom: 1px solid #f7fafc;
    }

    .label {
      color: #718096;
      font-size: 0.9rem;
    }

    .value {
      font-weight: 600;
      color: #2d3748;
    }

    .map-placeholder {
      background: #ebf8ff;
      border: 2px dashed #bee3f8;
      border-radius: 10px;
      height: 250px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 1rem;
    }

    .map-content {
      text-align: center;
      color: #4a5568;
    }

    .pin {
      font-size: 3rem;
    }

    .refresh-info {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      color: #718096;
      font-size: 0.875rem;
    }

    .dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #a0aec0;
    }

    .dot.active {
      background: #48bb78;
      animation: pulse 1.5s infinite;
    }

    .error-text {
      color: #e53e3e;
    }

    @keyframes pulse {
      0%, 100% {
        opacity: 1;
      }
      50% {
        opacity: 0.4;
      }
    }
  `]
})
export class TrackingComponent implements OnInit, OnDestroy {
  bookingId: number | null = null;
  tracking: TrackingData | null = null;
  error = '';
  private sub: Subscription | null = null;

  constructor(private route: ActivatedRoute, private trackingService: TrackingService) {}

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      if (params['bookingId']) {
        this.bookingId = +params['bookingId'];
        this.startTracking();
      }
    });
  }

  startTracking() {
    this.sub = interval(5000).pipe(
      switchMap(() => this.trackingService.getLocation(this.bookingId!))
    ).subscribe({
      next: (data) => { this.tracking = data; this.error = ''; },
      error: () => this.error = 'Unable to fetch driver location.'
    });

    // Initial fetch
    this.trackingService.getLocation(this.bookingId!).subscribe({
      next: (data) => this.tracking = data,
      error: () => this.error = 'Unable to fetch driver location.'
    });
  }

  ngOnDestroy() { this.sub?.unsubscribe(); }
}
