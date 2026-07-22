import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="landing">

      <!-- Navbar -->
      <nav class="navbar">
        <div class="logo">🚗 TransPortPro</div>
        <div class="nav-links">
          <a routerLink="/auth/login" class="btn-outline">Sign In</a>
          <a routerLink="/auth/register" class="btn-solid">Get Started</a>
        </div>
      </nav>

      <!-- Hero -->
      <section class="hero">
        <div class="hero-content">
          <h1>Your Ride, <span class="highlight">Your Way</span></h1>
          <p>Fast, reliable, and affordable transport at your fingertips. Book a ride in seconds and track your driver
            in real time.</p>
          <div class="hero-actions">
            <a routerLink="/auth/register" class="btn-hero-primary">Book a Ride</a>
            <a routerLink="/auth/login" class="btn-hero-secondary">Sign In</a>
          </div>
        </div>
        <div class="hero-visual">
          <div class="visual-card">
            <div class="visual-icon">🚕</div>
            <p class="visual-text">Instant Booking</p>
          </div>
          <div class="visual-card">
            <div class="visual-icon">📍</div>
            <p class="visual-text">Real-time GPS</p>
          </div>
          <div class="visual-card">
            <div class="visual-icon">💳</div>
            <p class="visual-text">Easy Payment</p>
          </div>
        </div>
      </section>

      <!-- Features -->
      <section class="features">
        <h2>Why TransPortPro?</h2>
        <div class="features-grid">
          <div class="feature-card">
            <span class="feature-icon">⚡</span>
            <h3>Instant Booking</h3>
            <p>Book your ride in under 30 seconds with our streamlined booking process.</p>
          </div>
          <div class="feature-card">
            <span class="feature-icon">📡</span>
            <h3>Live Tracking</h3>
            <p>Track your driver's location in real time from pickup to destination.</p>
          </div>
          <div class="feature-card">
            <span class="feature-icon">🔒</span>
            <h3>Safe & Secure</h3>
            <p>All rides are monitored and payments are fully encrypted and secure.</p>
          </div>
          <div class="feature-card">
            <span class="feature-icon">💰</span>
            <h3>Best Prices</h3>
            <p>Transparent pricing with no hidden fees. Pay only what you see.</p>
          </div>
        </div>
      </section>

      <!-- CTA -->
      <section class="cta">
        <h2>Ready to ride?</h2>
        <p>Join thousands of happy passengers using TransPortPro every day.</p>
        <a routerLink="/auth/register" class="btn-cta">Create Free Account</a>
      </section>

      <!-- Footer -->
      <footer class="footer">
        <p>© 2024 TransPortPro. All rights reserved.</p>
      </footer>

    </div>
  `,
  styles: [`
    .landing {
      min-height: 100vh;
      background: #fff;
    }

    .navbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 1.25rem 4rem;
      background: white;
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
      position: sticky;
      top: 0;
      z-index: 100;
    }

    .logo {
      font-size: 1.4rem;
      font-weight: 700;
      color: #2b6cb0;
    }

    .nav-links {
      display: flex;
      gap: 1rem;
    }

    .btn-outline {
      padding: 0.5rem 1.25rem;
      border: 2px solid #4299e1;
      color: #4299e1;
      border-radius: 8px;
      text-decoration: none;
      font-weight: 600;
    }

    .btn-outline:hover {
      background: #4299e1;
      color: white;
    }

    .btn-solid {
      padding: 0.5rem 1.25rem;
      background: #4299e1;
      color: white;
      border-radius: 8px;
      text-decoration: none;
      font-weight: 600;
    }

    .btn-solid:hover {
      background: #3182ce;
    }

    .hero {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 5rem 4rem;
      background: linear-gradient(135deg, #ebf8ff 0%, #e9d8fd 100%);
      gap: 3rem;
    }

    .hero-content {
      flex: 1;
    }

    h1 {
      font-size: 3.5rem;
      font-weight: 800;
      color: #1a202c;
      line-height: 1.15;
      margin-bottom: 1.25rem;
    }

    .highlight {
      color: #4299e1;
    }

    .hero-content p {
      font-size: 1.15rem;
      color: #4a5568;
      margin-bottom: 2rem;
      max-width: 480px;
      line-height: 1.7;
    }

    .hero-actions {
      display: flex;
      gap: 1rem;
    }

    .btn-hero-primary {
      padding: 0.85rem 2rem;
      background: #4299e1;
      color: white;
      border-radius: 10px;
      text-decoration: none;
      font-weight: 700;
      font-size: 1rem;
    }

    .btn-hero-primary:hover {
      background: #3182ce;
    }

    .btn-hero-secondary {
      padding: 0.85rem 2rem;
      background: white;
      color: #4299e1;
      border: 2px solid #4299e1;
      border-radius: 10px;
      text-decoration: none;
      font-weight: 700;
      font-size: 1rem;
    }

    .btn-hero-secondary:hover {
      background: #4299e1;
      color: white;
    }

    .hero-visual {
      display: flex;
      flex-direction: column;
      gap: 1rem;
    }

    .visual-card {
      background: white;
      padding: 1.5rem 2rem;
      border-radius: 14px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
      text-align: center;
      min-width: 160px;
    }

    .visual-icon {
      font-size: 2.5rem;
    }

    .visual-text {
      margin-top: 0.5rem;
      font-weight: 600;
      color: #2d3748;
    }

    .features {
      padding: 5rem 4rem;
      background: #f7fafc;
      text-align: center;
    }

    .features h2 {
      font-size: 2.25rem;
      font-weight: 700;
      color: #1a202c;
      margin-bottom: 3rem;
    }

    .features-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 1.5rem;
    }

    .feature-card {
      background: white;
      padding: 2rem 1.5rem;
      border-radius: 14px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.06);
    }

    .feature-card:hover {
      transform: translateY(-4px);
      transition: transform 0.2s;
    }

    .feature-icon {
      font-size: 2.5rem;
    }

    .feature-card h3 {
      margin: 1rem 0 0.5rem;
      color: #2d3748;
      font-size: 1.1rem;
    }

    .feature-card p {
      color: #718096;
      font-size: 0.9rem;
      line-height: 1.6;
    }

    .cta {
      padding: 5rem 4rem;
      text-align: center;
      background: linear-gradient(135deg, #4299e1, #667eea);
      color: white;
    }

    .cta h2 {
      font-size: 2.25rem;
      font-weight: 700;
      margin-bottom: 1rem;
    }

    .cta p {
      font-size: 1.1rem;
      margin-bottom: 2rem;
      opacity: 0.9;
    }

    .btn-cta {
      padding: 0.85rem 2rem;
      background: white;
      color: #4299e1;
      border-radius: 10px;
      text-decoration: none;
      font-weight: 700;
      font-size: 1rem;
    }

    .btn-cta:hover {
      background: #ebf8ff;
    }

    .footer {
      padding: 1.5rem 4rem;
      background: #1a202c;
      color: #a0aec0;
      text-align: center;
      font-size: 0.9rem;
    }

    @media (max-width: 768px) {
      .navbar {
        padding: 1rem 1.5rem;
      }
      .hero {
        flex-direction: column;
        padding: 3rem 1.5rem;
        text-align: center;
      }
      h1 {
        font-size: 2.25rem;
      }
      .hero-visual {
        flex-direction: row;
        justify-content: center;
      }
      .features {
        padding: 3rem 1.5rem;
      }
      .features-grid {
        grid-template-columns: repeat(2, 1fr);
      }
      .cta {
        padding: 3rem 1.5rem;
      }
    }
  `]
})
export class HomeComponent {}
