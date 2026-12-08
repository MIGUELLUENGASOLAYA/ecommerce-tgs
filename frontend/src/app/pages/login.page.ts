import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { mensajeError } from '../core/models';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <div class="card login">
      <h1>{{ modoRegistro() ? 'Crear cuenta' : 'Iniciar sesión' }}</h1>
      <form (ngSubmit)="enviar()">
        @if (modoRegistro()) {
          <label>Nombre <input name="nombre" [(ngModel)]="nombre" required></label>
        }
        <label>Email <input name="email" type="email" [(ngModel)]="email" required></label>
        <label>Contraseña <input name="password" type="password" [(ngModel)]="password" required></label>
        <button class="primario" type="submit" [disabled]="cargando()">
          {{ modoRegistro() ? 'Registrarme' : 'Entrar' }}
        </button>
      </form>
      @if (error()) { <p class="error">{{ error() }}</p> }
      @if (mensaje()) { <p class="ok">{{ mensaje() }}</p> }
      <p>
        <a href="" (click)="$event.preventDefault(); cambiarModo()">
          {{ modoRegistro() ? '¿Ya tienes cuenta? Inicia sesión' : '¿No tienes cuenta? Regístrate' }}
        </a>
      </p>
    </div>
  `,
  styles: [`.login { max-width: 380px; margin: 40px auto; } form { display: grid; gap: 12px; }`]
})
export class LoginPage {
  private auth = inject(AuthService);
  private router = inject(Router);

  modoRegistro = signal(false);
  cargando = signal(false);
  error = signal('');
  mensaje = signal('');
  nombre = '';
  email = '';
  password = '';

  cambiarModo() {
    this.modoRegistro.update(v => !v);
    this.error.set('');
    this.mensaje.set('');
  }

  enviar() {
    this.error.set('');
    this.mensaje.set('');
    this.cargando.set(true);

    if (this.modoRegistro()) {
      this.auth.registrar(this.nombre, this.email, this.password).subscribe({
        next: () => { this.mensaje.set('Cuenta creada. Ahora inicia sesión.'); this.modoRegistro.set(false); this.cargando.set(false); },
        error: e => { this.error.set(mensajeError(e)); this.cargando.set(false); },
      });
    } else {
      this.auth.login(this.email, this.password).subscribe({
        next: () => this.router.navigate(['/catalogo']),
        error: e => { this.error.set(mensajeError(e)); this.cargando.set(false); },
      });
    }
  }
}