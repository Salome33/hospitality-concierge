import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpClientModule, HttpHeaders } from '@angular/common/http';

type AuthResponse = { token: string; email: string };
type ItineraryResponse = { city: string; days: number; plan: string[] };
type ServiceRequestResponse = { requestId: string; status: string; message: string };

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, HttpClientModule],
  template: `
    <div class="container" [class.auth-only]="!token">
      <header class="hero">
        <div>
          <p class="eyebrow">Hospitality</p>
          <h1>Conserjería Virtual</h1>
          <p class="subtitle" *ngIf="!token">Inicia sesión para acceder al módulo de conserjería.</p>
          <p class="subtitle" *ngIf="token">Genera itinerarios y gestiona solicitudes del huésped.</p>
        </div>
        <button class="danger" *ngIf="token" (click)="logout()">Cerrar sesión</button>
      </header>

      <section class="card auth-card" *ngIf="!token">
        <h2>Acceso</h2>
        <div class="notice" *ngIf="message">{{ message }}</div>
        <input [(ngModel)]="email" placeholder="Correo electrónico" />
        <input [(ngModel)]="password" type="password" placeholder="Contraseña" />
        <div class="actions">
          <button (click)="register()">Registro</button>
          <button (click)="login()">Iniciar sesión</button>
        </div>
      </section>

      <section class="card module-card" *ngIf="token">
        <h2>Servicios de conserjería</h2>
        <div class="notice" *ngIf="message">{{ message }}</div>

        <div class="grid">
          <div class="result-box">
            <h3>Itinerario (IA simulada)</h3>
            <input [(ngModel)]="city" placeholder="Ciudad (ej: Cartagena)" />
            <input [(ngModel)]="guestProfile" placeholder="Perfil (ej: pareja, aventura)" />
            <input [(ngModel)]="days" type="number" min="1" max="7" placeholder="Días" />
            <button (click)="createItinerary()">Generar itinerario</button>
          </div>

          <div class="result-box">
            <h3>Solicitud del huésped</h3>
            <input [(ngModel)]="requestType" placeholder="Tipo (TAXI/RESTAURANTE/LIMPIEZA)" />
            <textarea [(ngModel)]="requestDetails" rows="4" placeholder="Detalles de la solicitud"></textarea>
            <button (click)="createRequest()">Crear solicitud</button>
            <input [(ngModel)]="requestId" placeholder="ID de solicitud (para consultar)" />
            <button (click)="getRequest()">Consultar estado</button>
          </div>
        </div>
      </section>

      <section class="card" *ngIf="token">
        <h2>Resultados</h2>

        <div class="result-box" *ngIf="itinerary">
          <h3>Itinerario</h3>
          <p><strong>Ciudad:</strong> {{ itinerary.city }}</p>
          <p><strong>Días:</strong> {{ itinerary.days }}</p>
          <ul>
            <li *ngFor="let item of itinerary.plan">{{ item }}</li>
          </ul>
        </div>

        <div class="result-box" *ngIf="serviceRequest">
          <h3>Solicitud</h3>
          <p><strong>ID:</strong> {{ serviceRequest.requestId }}</p>
          <p><strong>Estado:</strong> <span class="badge">{{ serviceRequest.status }}</span></p>
          <p>{{ serviceRequest.message }}</p>
        </div>
      </section>
    </div>
  `
})
export class AppComponent {
  private http = inject(HttpClient);
  private api = 'http://localhost:8080/api';

  email = '';
  password = '';
  token = localStorage.getItem('token') ?? '';
  message = '';

  city = '';
  guestProfile = '';
  days = 1;
  itinerary: ItineraryResponse | null = null;

  requestType = '';
  requestDetails = '';
  requestId = '';
  serviceRequest: ServiceRequestResponse | null = null;

  register() {
    this.http.post<AuthResponse>(`${this.api}/auth/register`, { email: this.email, password: this.password })
      .subscribe({
        next: (res) => this.saveToken(res.token, 'Registro exitoso'),
        error: (err) => this.message = err?.error?.error ?? 'Error en el registro'
      });
  }

  login() {
    this.http.post<AuthResponse>(`${this.api}/auth/login`, { email: this.email, password: this.password })
      .subscribe({
        next: (res) => this.saveToken(res.token, 'Inicio de sesión exitoso'),
        error: (err) => this.message = err?.error?.error ?? 'Error al iniciar sesión'
      });
  }

  createItinerary() {
    this.http.post<ItineraryResponse>(`${this.api}/concierge/itinerary`,
      { city: this.city, guestProfile: this.guestProfile, days: this.days },
      { headers: this.authHeaders() }
    ).subscribe({
      next: (res) => { this.itinerary = res; this.message = 'Itinerario generado.'; },
      error: (err) => this.message = err?.error?.error ?? 'No se pudo generar el itinerario.'
    });
  }

  createRequest() {
    this.http.post<ServiceRequestResponse>(`${this.api}/concierge/requests`,
      { type: this.requestType, details: this.requestDetails },
      { headers: this.authHeaders() }
    ).subscribe({
      next: (res) => { this.serviceRequest = res; this.requestId = res.requestId; this.message = 'Solicitud creada.'; },
      error: (err) => this.message = err?.error?.error ?? 'No se pudo crear la solicitud.'
    });
  }

  getRequest() {
    this.http.get<ServiceRequestResponse>(`${this.api}/concierge/requests/${encodeURIComponent(this.requestId)}`,
      { headers: this.authHeaders() }
    ).subscribe({
      next: (res) => { this.serviceRequest = res; this.message = 'Estado consultado.'; },
      error: (err) => this.message = err?.error?.error ?? 'No se pudo consultar la solicitud.'
    });
  }

  logout() {
    this.token = '';
    localStorage.removeItem('token');
    this.message = 'Sesión cerrada.';
    this.itinerary = null;
    this.serviceRequest = null;
  }

  private authHeaders() {
    return new HttpHeaders({ Authorization: `Bearer ${this.token}` });
  }

  private saveToken(token: string, msg: string) {
    this.token = token;
    localStorage.setItem('token', token);
    this.message = msg;
  }
}

