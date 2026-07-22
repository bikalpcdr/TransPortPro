import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Driver } from '../../shared/models/driver.model';

@Injectable({ providedIn: 'root' })
export class DriverService {
  // Gateway routes: /api/drivers/**
  private url = `${environment.apiUrl}/api/drivers`;

  constructor(private http: HttpClient) {}

  getAll() { return this.http.get<Driver[]>(this.url); }
  getById(id: number) { return this.http.get<Driver>(`${this.url}/${id}`); }
  getAvailable() { return this.http.get<Driver[]>(`${this.url}/available`); }
}
