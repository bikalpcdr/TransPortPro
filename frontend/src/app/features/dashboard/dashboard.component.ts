import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RouterLink} from '@angular/router';
import {BookingService} from '../../core/services/booking.service';
import {AuthService} from '../../core/services/auth.service';
import {Booking} from '../../shared/models/booking.model';
import {User} from '../../shared/models/user.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="dashboard">
      <div class="header">
        <div>
          <h1>Dashboard</h1>
          <p>Welcome back, {{ user?.firstName }}!</p>
        </div>
        <button class="logout-btn" (click)="logout()">Logout</button>
      </div>

      <div class="stats">
        <div class="stat-card">
          <span class="stat-value">{{ totalBookings }}</span>
          <span class="stat-label">Total Bookings</span>
        </div>
        <div class="stat-card">
          <span class="stat-value">{{ activeBookings }}</span>
          <span class="stat-label">Active</span>
        </div>
        <div class="stat-card">
          <span class="stat-value">{{ completedBookings }}</span>
          <span class="stat-label">Completed</span>
        </div>
      </div>

      <div class="actions">
        <a routerLink="/bookings/new" class="action-btn primary">+ New Booking</a>
        <a routerLink="/bookings" class="action-btn secondary">View All Bookings</a>
        <a routerLink="/tracking" class="action-btn secondary">Track Ride</a>
      </div>

      <div class="recent">
        <h3>Recent Bookings</h3>
        <div *ngIf="loading" class="loading">Loading...</div>
        <div *ngIf="!loading && recentBookings.length === 0" class="empty">No bookings yet.</div>
        <div class="booking-list" *ngIf="!loading">
          <div class="booking-item" *ngFor="let b of recentBookings">
            <div class="booking-info">
              <span class="from">{{ b.pickupLocation }}</span>
              <span class="arrow">→</span>
              <span class="to">{{ b.dropoffLocation }}</span>
            </div>
            <span class="badge" [class]="b.status.toLowerCase()">{{ b.status }}</span>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .dashboard {
      padding: 2rem;
      max-width: 1000px;
      margin: 0 auto;
    }

    .header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 2rem;
    }

    h1 {
      margin: 0;
      color: #1a202c;
      font-size: 2rem;
    }

    .header p {
      color: #718096;
      margin: 0.25rem 0 0;
    }

    .logout-btn {
      padding: 0.5rem 1rem;
      background: #fed7d7;
      color: #c53030;
      border: none;
      border-radius: 8px;
      cursor: pointer;
      font-weight: 500;
    }

    .stats {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 1rem;
      margin-bottom: 2rem;
    }

    .stat-card {
      background: white;
      padding: 1.5rem;
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
      text-align: center;
    }

    .stat-value {
      display: block;
      font-size: 2.5rem;
      font-weight: 700;
      color: #4299e1;
    }

    .stat-label {
      color: #718096;
      font-size: 0.9rem;
    }

    .actions {
      display: flex;
      gap: 1rem;
      margin-bottom: 2rem;
      flex-wrap: wrap;
    }

    .action-btn {
      padding: 0.75rem 1.5rem;
      border-radius: 8px;
      text-decoration: none;
      font-weight: 600;
      font-size: 0.95rem;
    }

    .action-btn.primary {
      background: #4299e1;
      color: white;
    }

    .action-btn.secondary {
      background: white;
      color: #4299e1;
      border: 1px solid #4299e1;
    }

    .recent {
      background: white;
      padding: 1.5rem;
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    }

    h3 {
      margin: 0 0 1rem;
      color: #2d3748;
    }

    .booking-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 0.75rem 0;
      border-bottom: 1px solid #f7fafc;
    }

    .booking-info {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      color: #4a5568;
    }

    .arrow {
      color: #a0aec0;
    }

    .badge {
      padding: 0.25rem 0.75rem;
      border-radius: 20px;
      font-size: 0.8rem;
      font-weight: 600;
      text-transform: uppercase;
    }

    .badge.pending {
      background: #fefcbf;
      color: #744210;
    }

    .badge.confirmed {
      background: #bee3f8;
      color: #2a4365;
    }

    .badge.in_progress {
      background: #c6f6d5;
      color: #22543d;
    }

    .badge.completed {
      background: #e9d8fd;
      color: #44337a;
    }

    .badge.cancelled {
      background: #fed7d7;
      color: #742a2a;
    }

    .loading, .empty {
      color: #a0aec0;
      text-align: center;
      padding: 1rem;
    }
  `]
})
export class DashboardComponent implements OnInit {
  user: User | null = null;
  recentBookings: Booking[] = [];
  loading = true;

  get totalBookings() {
    return this.recentBookings.length;
  }

  get activeBookings() {
    return this.recentBookings.filter(b => ['PENDING', 'CONFIRMED', 'IN_PROGRESS'].includes(b.status)).length;
  }

  get completedBookings() {
    return this.recentBookings.filter(b => b.status === 'COMPLETED').length;
  }

  constructor(private bookingService: BookingService, private auth: AuthService) {
  }

  ngOnInit() {
    this.user = this.auth.getCurrentUser();
    this.bookingService.getAll().subscribe({
      next: (data) => {
        this.recentBookings = data.slice(0, 5);
        this.loading = false;
      },
      error: () => this.loading = false
    });
  }

  logout() {
    this.auth.logout();
  }
}
