import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Producto, ProductoRequest, mensajeError } from '../core/models';

@Component({
  selector: 'app-admin-productos',
  imports: [FormsModule, CurrencyPipe],
  template: `
    <h1>Gestión de productos</h1>

    <form class="card fila" (ngSubmit)="crear()">
      <label>Nombre <input name="nombre" [(ngModel)]="nuevo.nombre" required></label>
      <label>Descripción <input name="descripcion" [(ngModel)]="nuevo.descripcion"></label>
      <label>Categoría <input name="categoria" [(ngModel)]="nuevo.categoria" required></label>
      <label>Precio <input name="precio" type="number" [(ngModel)]="nuevo.precio"></label>
      <label>Stock <input name="stock" type="number" [(ngModel)]="nuevo.stock"></label>
      <button class="primario" type="submit">Crear producto</button>
    </form>

    @if (error()) { <p class="error">{{ error() }}</p> }
    @if (mensaje()) { <p class="ok">{{ mensaje() }}</p> }

    <table class="card">
      <tr><th>ID</th><th>Nombre</th><th>Categoría</th><th>Precio</th><th>Stock</th><th>Estado</th><th>Acciones</th></tr>
      @for (p of productos(); track p.id) {
        <tr>
          <td>{{ p.id }}</td>
          <td>{{ p.nombre }}</td>
          <td>{{ p.categoria }}</td>
          <td>{{ p.precio | currency:'COP':'symbol-narrow':'1.0-0' }}</td>
          <td>
            <input #stock type="number" [value]="p.stock" style="width: 80px">
            <button (click)="guardarStock(p, +stock.value)">Guardar</button>
          </td>
          <td><span class="etiqueta">{{ p.activo ? 'Activo' : 'Inactivo' }}</span></td>
          <td>
            @if (p.activo) {
  <button class="peligro" (click)="desactivar(p)">Desactivar</button>
} @else {
  <span style="color: #5a6675">Dado de baja</span>
}
          </td>
        </tr>
      }
    </table>
  `,
  styles: [`table { margin-top: 14px; padding: 0; } form { margin-bottom: 14px; }`]
})
export class AdminProductosPage implements OnInit {
  private api = inject(ApiService);
  productos = signal<Producto[]>([]);
  error = signal('');
  mensaje = signal('');
  nuevo: ProductoRequest = this.vacio();

  ngOnInit() { this.cargar(); }

  cargar() {
    this.api.listarProductos().subscribe({ next: p => this.productos.set(p), error: e => this.error.set(mensajeError(e)) });
  }

  crear() {
    this.limpiar();
    this.api.crearProducto(this.nuevo).subscribe({
      next: p => { this.mensaje.set(`Producto "${p.nombre}" creado`); this.nuevo = this.vacio(); this.cargar(); },
      error: e => this.error.set(mensajeError(e)),     // aquí verás los errores 400 de validación
    });
  }

  guardarStock(p: Producto, cantidad: number) {
    this.limpiar();
    this.api.actualizarStock(p.id, cantidad).subscribe({
      next: () => { this.mensaje.set(`Stock de "${p.nombre}" actualizado a ${cantidad}`); this.cargar(); },
      error: e => this.error.set(mensajeError(e)),
    });
  }

  desactivar(p: Producto) {
    if (!confirm(`¿Desactivar "${p.nombre}"?`)) return;
    this.limpiar();
    this.api.eliminarProducto(p.id).subscribe({
      next: () => { this.mensaje.set(`"${p.nombre}" desactivado (borrado lógico)`); this.cargar(); },
      error: e => this.error.set(mensajeError(e)),
    });
  }

  private limpiar() { this.error.set(''); this.mensaje.set(''); }
  private vacio(): ProductoRequest { return { nombre: '', descripcion: '', categoria: '', precio: 0, stock: 0 }; }
}