import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Rol, Usuario, mensajeError } from '../core/models';

@Component({
  selector: 'app-usuarios',
  imports: [FormsModule],
  template: `
    <h1>Gestión de usuarios</h1>

    <form class="card fila" (ngSubmit)="crear()">
      <label>Nombre <input name="nombre" [(ngModel)]="nuevo.nombre" required></label>
      <label>Email <input name="email" type="email" [(ngModel)]="nuevo.email" required></label>
      <label>Contraseña <input name="password" type="password" [(ngModel)]="nuevo.password" required></label>
      <label>Rol
        <select name="rol" [(ngModel)]="nuevo.rol">
          <option value="CLIENTE">CLIENTE</option>
          <option value="ADMIN">ADMIN</option>
        </select>
      </label>
      <button class="primario" type="submit">Crear usuario</button>
    </form>

    @if (error()) { <p class="error">{{ error() }}</p> }
    @if (mensaje()) { <p class="ok">{{ mensaje() }}</p> }

    <table class="card">
      <tr><th>ID</th><th>Nombre</th><th>Email</th><th>Rol</th><th>Estado</th><th>Acciones</th></tr>
      @for (u of usuarios(); track u.id) {
        <tr>
          <td>{{ u.id }}</td>
          <td>{{ u.nombre }}</td>
          <td>{{ u.email }}</td>
          <td>
            <select (change)="cambiarRol(u, $any($event.target).value)">
              <option value="CLIENTE" [selected]="u.rol === 'CLIENTE'">CLIENTE</option>
              <option value="ADMIN" [selected]="u.rol === 'ADMIN'">ADMIN</option>
            </select>
          </td>
          <td><span class="etiqueta">{{ u.activo ? 'Activo' : 'Inactivo' }}</span></td>
          <td>
            <button [class.peligro]="u.activo" (click)="cambiarEstado(u)">
              {{ u.activo ? 'Desactivar' : 'Activar' }}
            </button>
          </td>
        </tr>
      }
    </table>
  `,
  styles: [`table { margin-top: 14px; padding: 0; } form { margin-bottom: 14px; }`]
})
export class UsuariosPage implements OnInit {
  private api = inject(ApiService);
  usuarios = signal<Usuario[]>([]);
  error = signal('');
  mensaje = signal('');
  nuevo: { nombre: string; email: string; password: string; rol: Rol } = this.vacio();

  ngOnInit() { this.cargar(); }

  cargar() {
    this.api.listarUsuarios().subscribe({ next: u => this.usuarios.set(u), error: e => this.error.set(mensajeError(e)) });
  }

  crear() {
    this.limpiar();
    this.api.crearUsuario(this.nuevo).subscribe({
      next: u => { this.mensaje.set(`Usuario ${u.email} creado como ${u.rol}`); this.nuevo = this.vacio(); this.cargar(); },
      error: e => this.error.set(mensajeError(e)),     // aquí verás el 409 si el email ya existe
    });
  }

  cambiarRol(u: Usuario, rol: Rol) {
    this.limpiar();
    this.api.cambiarRol(u.id, rol).subscribe({
      next: () => { this.mensaje.set(`${u.email} ahora es ${rol}`); this.cargar(); },
      error: e => this.error.set(mensajeError(e)),
    });
  }

  cambiarEstado(u: Usuario) {
    this.limpiar();
    this.api.cambiarEstado(u.id, !u.activo).subscribe({
      next: () => { this.mensaje.set(`${u.email} ${u.activo ? 'desactivado' : 'activado'}`); this.cargar(); },
      error: e => this.error.set(mensajeError(e)),
    });
  }

  private limpiar() { this.error.set(''); this.mensaje.set(''); }
  private vacio() { return { nombre: '', email: '', password: '', rol: 'CLIENTE' as Rol }; }
}