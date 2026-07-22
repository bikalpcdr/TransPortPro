import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';
import {AuthService} from '../../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-container">
      <div class="auth-card">
        <h2>Create Account</h2>
        <p class="subtitle">Join TransPortPro today</p>

        <form [formGroup]="form" (ngSubmit)="onSubmit()">
          <div class="row">
            <div class="form-group">
              <label>First Name</label>
              <input type="text" formControlName="firstName" placeholder="First name"/>
              <span class="hint" *ngIf="form.get('firstName')?.touched && form.get('firstName')?.invalid">Min 2 characters</span>
            </div>
            <div class="form-group">
              <label>Last Name</label>
              <input type="text" formControlName="lastName" placeholder="Last name"/>
            </div>
          </div>
          <div class="form-group">
            <label>Email</label>
            <input type="email" formControlName="email" placeholder="Enter your email"/>
          </div>
          <div class="form-group">
            <label>Phone <small>(10 digits)</small></label>
            <input type="tel" formControlName="phone" placeholder="e.g. 9876543210" maxlength="10"/>
            <span class="hint" *ngIf="form.get('phone')?.touched && form.get('phone')?.invalid">Must be exactly 10 digits</span>
          </div>
          <div class="form-group">
            <label>Password</label>
            <input type="password" formControlName="password" placeholder="Min 8 chars, include A-Z, a-z, 0-9, special char"/>
            <span class="hint" *ngIf="form.get('password')?.touched && form.get('password')?.invalid">
              Min 8 chars with uppercase, lowercase, digit &amp; special character (&#64;#$%^&amp;+=)
            </span>
          </div>
          <div class="error" *ngIf="error">{{ error }}</div>
          <button type="submit" [disabled]="form.invalid || loading">
            {{ loading ? 'Creating account...' : 'Create Account' }}
          </button>
        </form>

        <p class="link">Already have an account? <a routerLink="/auth/login">Sign In</a></p>
      </div>
    </div>
  `,
  styles: [`
    .auth-container {
      display: flex;
      justify-content: center;
      align-items: center;
      min-height: 100vh;
      background: #f0f4f8;
    }

    .auth-card {
      background: white;
      padding: 2rem;
      border-radius: 12px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
      width: 100%;
      max-width: 440px;
    }

    h2 {
      margin: 0 0 0.25rem;
      color: #1a202c;
      font-size: 1.75rem;
    }

    .subtitle {
      color: #718096;
      margin-bottom: 1.5rem;
    }

    .row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 1rem;
    }

    .form-group {
      margin-bottom: 1rem;
    }

    label {
      display: block;
      margin-bottom: 0.4rem;
      font-weight: 500;
      color: #4a5568;
      font-size: 0.9rem;
    }

    label small {
      color: #a0aec0;
      font-weight: 400;
    }

    input {
      width: 100%;
      padding: 0.65rem 0.9rem;
      border: 1px solid #e2e8f0;
      border-radius: 8px;
      font-size: 1rem;
      box-sizing: border-box;
      transition: border-color 0.2s;
    }

    input:focus {
      outline: none;
      border-color: #4299e1;
    }

    input.ng-invalid.ng-touched {
      border-color: #fc8181;
    }

    button {
      width: 100%;
      padding: 0.75rem;
      background: #48bb78;
      color: white;
      border: none;
      border-radius: 8px;
      font-size: 1rem;
      font-weight: 600;
      cursor: pointer;
      margin-top: 0.5rem;
      transition: background 0.2s;
    }

    button:hover:not(:disabled) {
      background: #38a169;
    }

    button:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

    .error {
      color: #e53e3e;
      font-size: 0.875rem;
      margin-bottom: 0.5rem;
    }

    .hint {
      color: #e53e3e;
      font-size: 0.78rem;
      margin-top: 0.25rem;
      display: block;
    }

    .link {
      text-align: center;
      margin-top: 1rem;
      color: #718096;
      font-size: 0.9rem;
    }

    .link a {
      color: #4299e1;
      text-decoration: none;
      font-weight: 500;
    }
  `]
})
export class RegisterComponent {
  // Password pattern matches backend: digit + lowercase + uppercase + special char
  private passwordPattern = /^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$/;
  // Phone pattern matches backend: exactly 10 digits
  private phonePattern = /^[0-9]{10}$/;

  form = this.fb.group({
    firstName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
    lastName: ['', Validators.maxLength(50)],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
    phone: ['', [Validators.required, Validators.pattern(this.phonePattern)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.pattern(this.passwordPattern)]]
  });
  loading = false;
  error = '';

  constructor(private fb: FormBuilder, private auth: AuthService, private router: Router) {
  }

  onSubmit() {
    if (this.form.invalid) return;
    this.loading = true;
    this.error = '';
    this.auth.register({
      firstName: this.form.value.firstName!,
      lastName: this.form.value.lastName || '',
      email: this.form.value.email!,
      phone: this.form.value.phone!,
      password: this.form.value.password!,
      preferredLanguage: 'en'
    }).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: (err) => {
        this.error = err.error?.message || 'Registration failed. Please try again.';
        this.loading = false;
      }
    });
  }
}
