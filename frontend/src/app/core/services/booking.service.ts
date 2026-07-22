import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Booking, CreateBookingRequest } from '../../shared/models/booking.model';

@Injectable({ providedIn: 'root' })
export class BookingService {
  // Gateway routes: /api/bookings/**
  private url = `${environment.apiUrl}/api/bookings`;

  constructor(private http: HttpClient) {}

  getAll() { return this.http.get<Booking[]>(this.url); }
  getById(id: number) { return this.http.get<Booking>(`${this.url}/${id}`); }
  create(data: CreateBookingRequest) { return this.http.post<Booking>(this.url, data); }
  cancel(id: number) { return this.http.put<Booking>(`${this.url}/${id}/cancel`, {}); }
}
