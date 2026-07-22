import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface Tracking {
  id: string;
  bookingId: number;
  driverId: number;
  latitude: number;
  longitude: number;
  speed: number;
  heading: number;
  altitude: number;
  accuracy: number;
  locationType: string;
  status: string;
  batteryLevel: number;
  timestamp: string;
}

@Injectable({ providedIn: 'root' })
export class TrackingService {
  // All requests go through gateway with service-name prefix
  private url = `${environment.apiUrl}/tracking-service/api/tracking`;

  constructor(private http: HttpClient) {}

  getLatest(bookingId: number) {
    return this.http.get<Tracking>(`${this.url}/booking/${bookingId}/latest`);
  }

  getHistory(bookingId: number) {
    return this.http.get<Tracking[]>(`${this.url}/booking/${bookingId}/history`);
  }

  getDriverLatest(driverId: number) {
    return this.http.get<Tracking>(`${this.url}/driver/${driverId}/latest`);
  }
}
