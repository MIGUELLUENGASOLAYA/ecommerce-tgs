import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="barra">
      <strong>🛒 Ecommerce TGS</strong>
      <nav>
        <a routerLink="/catalogo" routerLinkActive="activo">Catálogo</a>
        @if (auth.logueado()) {
          <a routerLink="/mis-ordenes" routerLinkActive="activo">Mis órdenes</a>
        }
        @if (auth.esAdmin()) {
          <a routerLink="/admin/productos" routerLinkActive="activo">Productos</a>
          <a routerLink="/admin/usuarios" routerLinkActive="activo">Usuarios</a>
          <a routerLink="/admin/reportes" routerLinkActive="activo">Reportes</a>
        }
      </nav>
      <span class="espacio"></span>
      @if (auth.usuario(); as u) {
        <span>{{ u.nombre }} <span class="etiqueta">{{ u.rol }}</span></span>
        <button (click)="auth.logout()">Salir</button>
      } @else {
        <a routerLink="/login">Iniciar sesión</a>
      }
    </header>
    <main class="contenedor"><router-outlet /></main>
  `,
  styles: [`
    .barra { display: flex; align-items: center; gap: 18px; padding: 12px 20px; background: #1f4e79; color: #fff; flex-wrap: wrap; }
    .barra a { color: #dbe7f5; text-decoration: none; font-weight: 600; }
    .barra a.activo { color: #fff; text-decoration: underline; }
    nav { display: flex; gap: 14px; }
    .espacio { flex: 1; }
    .barra button { border-color: #fff; color: #fff; background: transparent; }
  `]
})
export class App {
  auth = inject(AuthService);
}