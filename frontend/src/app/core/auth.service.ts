import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { API, LoginResponse, Usuario } from './models';

const CLAVE = 'tgs_sesion';

@Injectable({ providedIn: 'root' })   // un solo AuthService para toda la app
export class AuthService {
  private http = inject(HttpClient);   // inyección de dependencias, como @RequiredArgsConstructor
  private router = inject(Router);

  private sesion = signal<LoginResponse | null>(this.leer());

  // "computed": se recalculan solos cuando cambia la sesión
  usuario = computed(() => this.sesion()?.usuario ?? null);
  token = computed(() => this.sesion()?.token ?? null);
  logueado = computed(() => !!this.sesion());
  esAdmin = computed(() => this.usuario()?.rol === 'ADMIN');

  login(email: string, password: string) {
    return this.http.post<LoginResponse>(`${API}/auth/login`, { email, password })
      .pipe(tap(r => this.guardar(r)));          // si el login sale bien, guarda la sesión
  }

  registrar(nombre: string, email: string, password: string) {
    return this.http.post<Usuario>(`${API}/auth/registro`, { nombre, email, password });
  }

  logout() {
    localStorage.removeItem(CLAVE);
    this.sesion.set(null);
    this.router.navigate(['/login']);
  }

  private guardar(r: LoginResponse) {
    localStorage.setItem(CLAVE, JSON.stringify(r));
    this.sesion.set(r);
  }

  private leer(): LoginResponse | null {
    try { return JSON.parse(localStorage.getItem(CLAVE) ?? 'null'); } catch { return null; }
  }
}