import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BookingService } from '../../core/services/booking.service';
import { AuthService } from '../../core/services/auth.service';
import { Booking } from '../../shared/models/booking.model';

@Component({
  selector: 'app-booking-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page">
      <div class="page-header">
        <div>
          <h2>My Bookings</h2>
          <p>Manage all your transport bookings</p>
        </div>
        <a routerLink="/bookings/new" class="btn-primary">+ New Booking</a>
      </div>

      <div *ngIf="loading" class="loading">Loading bookings...</div>

      <div *ngIf="!loading && bookings.length === 0" class="empty">
        <p>No bookings found.</p>
        <a routerLink="/bookings/new" class="btn-primary">Book your first ride</a>
      </div>

      <div class="table-wrapper" *ngIf="!loading && bookings.length > 0">
        <table>
          <thead>
            <tr>
              <th>#</th>
              <th>Goods</th>
              <th>From</th>
              <th>To</th>
              <th>Price</th>
              <th>Status</th>
              <th>Date</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let b of bookings">
              <td>{{ b.id }}</td>
              <td>{{ b.goodsDescription }}</td>
              <td>{{ b.pickupAddress }}</td>
              <td>{{ b.dropAddress }}</td>
              <td>{{ (b.finalPrice || b.estimatedPrice) | number:'1.2-2' }}</td>
              <td><span class="badge" [class]="b.status.toLowerCase()">{{ b.status }}</span></td>
              <td>{{ b.createdAt | date:'short' }}</td>
              <td>
                <button *ngIf="b.status === 'PENDING'" class="btn-cancel" (click)="cancel(b)">Cancel</button>
                <a *ngIf="b.status === 'IN_PROGRESS'" [routerLink]="['/tracking']" [queryParams]="{bookingId: b.id}" class="btn-track">Track</a>
              </td>
            </tr>
          </tbody>
        </table>
        <div class="pagination" *ngIf="totalPages > 1">
          <button (click)="loadPage(currentPage - 1)" [disabled]="currentPage === 0">Prev</button>
          <span>Page {{ currentPage + 1 }} of {{ totalPages }}</span>
          <button (click)="loadPage(currentPage + 1)" [disabled]="currentPage === totalPages - 1">Next</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .page { padding: 2rem; max-width: 1100px; margin: 0 auto; }
    .page-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 2rem; }
    h2 { margin: 0; color: #1a202c; font-size: 1.75rem; }
    .page-header p { color: #718096; margin: 0.25rem 0 0; }
    .btn-primary { padding: 0.65rem 1.25rem; background: #4299e1; color: white; border-radius: 8px; text-decoration: none; font-weight: 600; }
    .table-wrapper { background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); overflow: hidden; }
    table { width: 100%; border-collapse: collapse; }
    th { background: #f7fafc; padding: 0.75rem 1rem; text-align: left; font-size: 0.85rem; color: #718096; text-transform: uppercase; letter-spacing: 0.05em; }
    td { padding: 0.85rem 1rem; border-bottom: 1px solid #f7fafc; color: #4a5568; font-size: 0.9rem; }
    .badge { padding: 0.25rem 0.65rem; border-radius: 20px; font-size: 0.78rem; font-weight: 600; text-transform: uppercase; }
    .badge.pending { background: #fefcbf; color: #744210; }
    .badge.confirmed { background: #bee3f8; color: #2a4365; }
    .badge.in_progress { background: #c6f6d5; color: #22543d; }
    .badge.completed { background: #e9d8fd; color: #44337a; }
    .badge.cancelled { background: #fed7d7; color: #742a2a; }
    .btn-cancel { padding: 0.3rem 0.75rem; background: #fed7d7; color: #c53030; border: none; border-radius: 6px; cursor: pointer; font-size: 0.85rem; }
    .btn-track { padding: 0.3rem 0.75rem; background: #c6f6d5; color: #22543d; border-radius: 6px; text-decoration: none; font-size: 0.85rem; }
    .pagination { display: flex; justify-content: center; align-items: center; gap: 1rem; padding: 1rem; }
    .pagination button { padding: 0.4rem 1rem; border: 1px solid #e2e8f0; border-radius: 6px; cursor: pointer; background: white; }
    .pagination button:disabled { opacity: 0.4; cursor: not-allowed; }
    .loading, .empty { text-align: center; padding: 3rem; color: #a0aec0; }
  `]
})
export class BookingListComponent implements OnInit {
  bookings: Booking[] = [];
  loading = true;
  currentPage = 0;
  totalPages = 0;
  private userId!: number;

  constructor(private bookingService: BookingService, private auth: AuthService) {}

  ngOnInit() {
    this.userId = this.auth.getCurrentUser()!.id;
    this.loadPage(0);
  }

  loadPage(page: number) {
    this.loading = true;
    this.bookingService.getByUser(this.userId, page).subscribe({
      next: (data) => {
        this.bookings = data.content;
        this.currentPage = data.number;
        this.totalPages = data.totalPages;
        this.loading = false;
      },
      error: () => this.loading = false
    });
  }

  cancel(booking: Booking) {
    this.bookingService.cancel(booking.id, 'Cancelled by user').subscribe({
      next: (updated) => this.bookings = this.bookings.map(b => b.id === updated.id ? updated : b)
    });
  }
}
