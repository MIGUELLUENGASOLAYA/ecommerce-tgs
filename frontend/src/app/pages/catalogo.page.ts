import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Orden, Producto, mensajeError } from '../core/models';

interface ItemCarrito { producto: Producto; cantidad: number; }

@Component({
  selector: 'app-catalogo',
  imports: [FormsModule, CurrencyPipe],
  template: `
    <h1>Catálogo</h1>

    <!-- Búsqueda por criterios -->
    <div class="card fila">
      <label>Nombre <input [(ngModel)]="nombre" placeholder="Ej: teclado"></label>
      <label>Categoría <input [(ngModel)]="categoria" placeholder="Ej: Tecnología"></label>
      <label>Precio mín. <input type="number" [(ngModel)]="precioMin"></label>
      <label>Precio máx. <input type="number" [(ngModel)]="precioMax"></label>
      <button class="primario" (click)="buscar()">Buscar</button>
      <button (click)="limpiar()">Limpiar</button>
    </div>

    @if (error()) { <p class="error">{{ error() }}</p> }

    @if (ultimaOrden(); as o) {
      <p class="ok">
        ✅ Orden #{{ o.id }} registrada {{ o.aleatoria ? '(pedido aleatorio)' : '' }} ·
        Subtotal {{ o.subtotal | currency:'COP':'symbol-narrow':'1.0-0' }} ·
        Descuento {{ o.porcentajeDescuento }}% (−{{ o.valorDescuento | currency:'COP':'symbol-narrow':'1.0-0' }}) ·
        <strong>Total {{ o.total | currency:'COP':'symbol-narrow':'1.0-0' }}</strong>
      </p>
    }

    <div class="layout">
      <!-- Productos -->
      <section class="grid">
        @for (p of productos(); track p.id) {
          <div class="card">
            <span class="etiqueta">{{ p.categoria }}</span>
            <h2>{{ p.nombre }}</h2>
            <p class="gris">{{ p.descripcion }}</p>
            <p class="precio">{{ p.precio | currency:'COP':'symbol-narrow':'1.0-0' }}</p>
            <p class="gris">Stock: {{ p.stock }}</p>
            <button (click)="agregar(p)" [disabled]="p.stock === 0">Agregar al carrito</button>
          </div>
        } @empty {
          <p>No se encontraron productos.</p>
        }
      </section>

      <!-- Carrito y pedido aleatorio -->
      <aside class="card lateral">
        <h2>🛒 Carrito</h2>
        @for (i of carrito(); track i.producto.id) {
          <div class="linea">
            <span>{{ i.cantidad }} × {{ i.producto.nombre }}</span>
            <button class="peligro" (click)="quitar(i.producto.id)">✕</button>
          </div>
        } @empty {
          <p class="gris">Vacío</p>
        }
        <p><strong>Subtotal: {{ totalCarrito() | currency:'COP':'symbol-narrow':'1.0-0' }}</strong></p>
        <p class="gris">El descuento lo calcula el servidor al confirmar.</p>
        <button class="primario" (click)="comprar()" [disabled]="carrito().length === 0 || cargando()">
          Confirmar compra
        </button>

        <hr>
        <h2>🎲 Pedido aleatorio</h2>
        <p class="gris">El sistema elige productos al azar, con 50 % de descuento dentro del rango vigente.</p>
        <label>Cantidad de productos <input type="number" min="1" [(ngModel)]="cantidadAleatoria"></label>
        <button (click)="comprarAleatorio()" [disabled]="cargando()">Pedir aleatorio</button>
      </aside>
    </div>
  `,
  styles: [`
    .layout { display: grid; grid-template-columns: 1fr 300px; gap: 16px; margin-top: 16px; align-items: start; }
    .precio { font-size: 20px; font-weight: 700; color: #1f4e79; margin: 6px 0; }
    .gris { color: #5a6675; font-size: 14px; }
    .lateral { display: grid; gap: 8px; }
    .linea { display: flex; justify-content: space-between; align-items: center; }
    .linea button { padding: 2px 8px; }
    hr { border: 0; border-top: 1px solid #e5e9ef; width: 100%; }
    @media (max-width: 800px) { .layout { grid-template-columns: 1fr; } }
  `]
})
export class CatalogoPage implements OnInit {
  private api = inject(ApiService);
  private router = inject(Router);
  auth = inject(AuthService);

  productos = signal<Producto[]>([]);
  carrito = signal<ItemCarrito[]>([]);
  ultimaOrden = signal<Orden | null>(null);
  error = signal('');
  cargando = signal(false);

  // Filtros de búsqueda
  nombre = '';
  categoria = '';
  precioMin: number | null = null;
  precioMax: number | null = null;
  cantidadAleatoria = 2;

  // Se recalcula solo cada vez que cambia el carrito
  totalCarrito = computed(() => this.carrito().reduce((suma, i) => suma + i.producto.precio * i.cantidad, 0));

  ngOnInit() {          // se ejecuta al abrir la página
    this.buscar();
  }

  buscar() {
    this.api.buscarProductos({ nombre: this.nombre, categoria: this.categoria, precioMin: this.precioMin, precioMax: this.precioMax })
      .subscribe({ next: p => this.productos.set(p), error: e => this.error.set(mensajeError(e)) });
  }

  limpiar() {
    this.nombre = ''; this.categoria = ''; this.precioMin = null; this.precioMax = null;
    this.buscar();
  }

  agregar(p: Producto) {
    const actual = this.carrito();
    const item = actual.find(i => i.producto.id === p.id);
    if (!item) {
      this.carrito.set([...actual, { producto: p, cantidad: 1 }]);
    } else if (item.cantidad < p.stock) {         // no deja pedir más de lo que hay
      this.carrito.set(actual.map(i => i.producto.id === p.id ? { ...i, cantidad: i.cantidad + 1 } : i));
    }
  }

  quitar(id: number) {
    this.carrito.set(this.carrito().filter(i => i.producto.id !== id));
  }

  comprar() {
    if (!this.auth.logueado()) { this.router.navigate(['/login']); return; }
    const items = this.carrito().map(i => ({ productoId: i.producto.id, cantidad: i.cantidad }));
    this.enviarOrden(this.api.crearOrden(items));
  }

  comprarAleatorio() {
    if (!this.auth.logueado()) { this.router.navigate(['/login']); return; }
    this.enviarOrden(this.api.crearOrdenAleatoria(this.cantidadAleatoria));
  }

  private enviarOrden(peticion: Observable<Orden>) {
    this.error.set('');
    this.cargando.set(true);
    peticion.subscribe({
      next: orden => {
        this.ultimaOrden.set(orden);     // muestra el resumen con el descuento
        this.carrito.set([]);
        this.cargando.set(false);
        this.buscar();                   // refresca el stock
      },
      error: e => { this.error.set(mensajeError(e)); this.cargando.set(false); },
    });
  }
}