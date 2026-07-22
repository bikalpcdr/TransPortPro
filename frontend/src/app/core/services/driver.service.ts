import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Driver } from '../../shared/models/driver.model';
import { Page } from '../../shared/models/page.model';

@Injectable({ providedIn: 'root' })
export class DriverService {
  // All requests go through gateway with service-name prefix
  private url = `${environment.apiUrl}/driver-service/api/drivers`;

  constructor(private http: HttpClient) {}

  getAll(page = 0, size = 20) {
    return this.http.get<Page<Driver>>(`${this.url}?page=${page}&size=${size}`);
  }

  getById(id: number) {
    return this.http.get<Driver>(`${this.url}/${id}`);
  }

  getByUserId(userId: number) {
    return this.http.get<Driver>(`${this.url}/user/${userId}`);
  }

  getAvailable() {
    return this.http.get<Driver[]>(`${this.url}/available`);
  }

  getNearby(latitude: number, longitude: number, radiusKm = 10) {
    return this.http.get<Driver[]>(`${this.url}/nearby?latitude=${latitude}&longitude=${longitude}&radiusKm=${radiusKm}`);
  }
}
