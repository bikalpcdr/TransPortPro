import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface TrackingData {
  bookingId: number;
  driverId: number;
  latitude: number;
  longitude: number;
  timestamp: string;
}

@Injectable({ providedIn: 'root' })
export class TrackingService {
  // Gateway routes: /api/tracking/**
  private url = `${environment.apiUrl}/api/tracking`;

  constructor(private http: HttpClient) {}

  getLocation(bookingId: number) {
    return this.http.get<TrackingData>(`${this.url}/${bookingId}`);
  }
}
