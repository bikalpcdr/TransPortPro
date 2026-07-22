import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginRequest, RegisterRequest, AuthResponse, User } from '../../shared/models/user.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  // All requests go through gateway with service-name prefix
  private url = `${environment.apiUrl}/user-service/auth`;
  private currentUserSubject = new BehaviorSubject<User | null>(this.getStoredUser());
  currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient, private router: Router) {}

  login(data: LoginRequest) {
    return this.http.post<AuthResponse>(`${this.url}/login`, data).pipe(
      tap(res => this.storeSession(res))
    );
  }

  register(data: RegisterRequest) {
    return this.http.post<AuthResponse>(`${this.url}/register`, data).pipe(
      tap(res => this.storeSession(res))
    );
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
    this.currentUserSubject.next(null);
    this.router.navigate(['/auth/login']);
  }

  getToken() { return localStorage.getItem('token'); }
  getRefreshToken() { return localStorage.getItem('refreshToken'); }
  isLoggedIn() { return !!this.getToken(); }
  getCurrentUser() { return this.currentUserSubject.value; }

  private storeSession(res: AuthResponse) {
    localStorage.setItem('token', res.token);
    localStorage.setItem('refreshToken', res.refreshToken);
    localStorage.setItem('user', JSON.stringify(res.user));
    this.currentUserSubject.next(res.user);
  }

  private getStoredUser(): User | null {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
  }
}
