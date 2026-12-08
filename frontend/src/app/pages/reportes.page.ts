import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { ApiService } from '../core/api.service';
import { ClienteFrecuente, Producto, ProductoVendido, mensajeError } from '../core/models';

@Component({
  selector: 'app-reportes',
  imports: [CurrencyPipe],
  template: `
    <h1>Reportes</h1>
    @if (error()) { <p class="error">{{ error() }}</p> }

    <div class="reportes">
      <section class="card">
        <h2>🏆 Top 5 más vendidos</h2>
        <table>
          <tr><th>#</th><th>Producto</th><th>Unidades</th><th>Valor vendido</th></tr>
          @for (p of topVendidos(); track p.productoId; let i = $index) {
            <tr>
              <td>{{ i + 1 }}</td><td>{{ p.nombre }}</td><td>{{ p.unidadesVendidas }}</td>
              <td>{{ p.valorVendido | currency:'COP':'symbol-narrow':'1.0-0' }}</td>
            </tr>
          } @empty { <tr><td colspan="4">Sin ventas todavía</td></tr> }
        </table>
      </section>

      <section class="card">
        <h2>⭐ Top 5 clientes frecuentes</h2>
        <table>
          <tr><th>#</th><th>Cliente</th><th>Órdenes</th><th>Total comprado</th></tr>
          @for (c of topClientes(); track c.usuarioId; let i = $index) {
            <tr>
              <td>{{ i + 1 }}</td><td>{{ c.nombre }}<br><small>{{ c.email }}</small></td><td>{{ c.cantidadOrdenes }}</td>
              <td>{{ c.totalComprado | currency:'COP':'symbol-narrow':'1.0-0' }}</td>
            </tr>
          } @empty { <tr><td colspan="4">Sin clientes todavía</td></tr> }
        </table>
      </section>

      <section class="card ancho">
        <h2>📦 Productos activos ({{ activos().length }})</h2>
        <table>
          <tr><th>ID</th><th>Producto</th><th>Categoría</th><th>Precio</th><th>Stock</th></tr>
          @for (p of activos(); track p.id) {
            <tr>
              <td>{{ p.id }}</td><td>{{ p.nombre }}</td><td>{{ p.categoria }}</td>
              <td>{{ p.precio | currency:'COP':'symbol-narrow':'1.0-0' }}</td><td>{{ p.stock }}</td>
            </tr>
          }
        </table>
      </section>
    </div>
  `,
  styles: [`
    .reportes { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
    .ancho { grid-column: 1 / -1; }
    @media (max-width: 800px) { .reportes { grid-template-columns: 1fr; } }
  `]
})
export class ReportesPage implements OnInit {
  private api = inject(ApiService);
  topVendidos = signal<ProductoVendido[]>([]);
  topClientes = signal<ClienteFrecuente[]>([]);
  activos = signal<Producto[]>([]);
  error = signal('');

  ngOnInit() {
    const fallo = (e: unknown) => this.error.set(mensajeError(e));
    this.api.topVendidos().subscribe({ next: d => this.topVendidos.set(d), error: fallo });
    this.api.topClientes().subscribe({ next: d => this.topClientes.set(d), error: fallo });
    this.api.productosActivos().subscribe({ next: d => this.activos.set(d), error: fallo });
  }
}