import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Booking, CreateBookingRequest } from '../../shared/models/booking.model';
import { Page } from '../../shared/models/page.model';

@Injectable({ providedIn: 'root' })
export class BookingService {
  // All requests go through gateway with service-name prefix
  private url = `${environment.apiUrl}/booking-service/api/bookings`;

  constructor(private http: HttpClient) {}

  create(userId: number, data: CreateBookingRequest) {
    return this.http.post<Booking>(`${this.url}/user/${userId}`, data);
  }

  getById(id: number) {
    return this.http.get<Booking>(`${this.url}/${id}`);
  }

  getByUser(userId: number, page = 0, size = 20) {
    return this.http.get<Page<Booking>>(`${this.url}/user/${userId}?page=${page}&size=${size}`);
  }

  getByDriver(driverId: number) {
    return this.http.get<Booking[]>(`${this.url}/driver/${driverId}`);
  }

  cancel(id: number, reason: string, cancelledBy = 'USER') {
    return this.http.put<Booking>(`${this.url}/${id}/cancel?reason=${encodeURIComponent(reason)}&cancelledBy=${cancelledBy}`, {});
  }

  updateStatus(id: number, status: string) {
    return this.http.put<Booking>(`${this.url}/${id}/status?status=${status}`, {});
  }
}
