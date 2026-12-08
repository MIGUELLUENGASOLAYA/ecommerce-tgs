import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { ApiService } from '../core/api.service';
import { Orden, mensajeError } from '../core/models';

@Component({
  selector: 'app-mis-ordenes',
  imports: [CurrencyPipe, DatePipe],
  template: `
    <h1>Mis órdenes</h1>
    @if (error()) { <p class="error">{{ error() }}</p> }

    @for (o of ordenes(); track o.id) {
      <div class="card orden">
        <div class="cabecera">
          <strong>Orden #{{ o.id }}</strong>
          <span>{{ o.fecha | date:'dd/MM/yyyy HH:mm' }}</span>
          @if (o.aleatoria) { <span class="etiqueta">🎲 Aleatoria</span> }
          <span class="etiqueta">{{ o.porcentajeDescuento }} % de descuento</span>
        </div>
        <table>
          <tr><th>Producto</th><th>Cantidad</th><th>Precio</th><th>Subtotal</th></tr>
          @for (d of o.detalles; track $index) {
            <tr>
              <td>{{ d.producto }}</td>
              <td>{{ d.cantidad }}</td>
              <td>{{ d.precioUnitario | currency:'COP':'symbol-narrow':'1.0-0' }}</td>
              <td>{{ d.subtotal | currency:'COP':'symbol-narrow':'1.0-0' }}</td>
            </tr>
          }
        </table>
        <p class="totales">
          Subtotal {{ o.subtotal | currency:'COP':'symbol-narrow':'1.0-0' }} ·
          Descuento −{{ o.valorDescuento | currency:'COP':'symbol-narrow':'1.0-0' }} ·
          <strong>Total {{ o.total | currency:'COP':'symbol-narrow':'1.0-0' }}</strong>
        </p>
      </div>
    } @empty {
      <p>Todavía no tienes órdenes.</p>
    }
  `,
  styles: [`
    .orden { margin-bottom: 14px; }
    .cabecera { display: flex; gap: 12px; align-items: center; margin-bottom: 10px; flex-wrap: wrap; }
    .totales { text-align: right; margin: 10px 0 0; }
  `]
})
export class MisOrdenesPage implements OnInit {
  private api = inject(ApiService);
  ordenes = signal<Orden[]>([]);
  error = signal('');

  ngOnInit() {
    this.api.misOrdenes().subscribe({
      next: o => this.ordenes.set(o),
      error: e => this.error.set(mensajeError(e)),
    });
  }
}