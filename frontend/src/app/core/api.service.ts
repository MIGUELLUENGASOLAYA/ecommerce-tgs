import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import {
  API, ClienteFrecuente, ItemOrden, Orden, Producto, ProductoRequest,
  ProductoVendido, Rol, Usuario
} from './models';

export interface FiltroProductos {
  nombre?: string; categoria?: string; precioMin?: number | null; precioMax?: number | null; activo?: boolean;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  // ---------- Productos ----------
  buscarProductos(f: FiltroProductos) {
    let params = new HttpParams();
    Object.entries(f).forEach(([k, v]) => {           // solo manda los filtros que tienen valor
      if (v !== null && v !== undefined && v !== '') params = params.set(k, String(v));
    });
    return this.http.get<Producto[]>(`${API}/productos/buscar`, { params });
  }
  listarProductos() { return this.http.get<Producto[]>(`${API}/productos`); }
  crearProducto(p: ProductoRequest) { return this.http.post<Producto>(`${API}/productos`, p); }
  actualizarStock(id: number, cantidad: number) { return this.http.patch<Producto>(`${API}/productos/${id}/stock`, { cantidad }); }
  eliminarProducto(id: number) { return this.http.delete<void>(`${API}/productos/${id}`); }

  // ---------- Órdenes ----------
  crearOrden(items: ItemOrden[]) { return this.http.post<Orden>(`${API}/ordenes`, { items }); }
  crearOrdenAleatoria(productos: number) { return this.http.post<Orden>(`${API}/ordenes/aleatoria`, null, { params: { productos } }); }
  misOrdenes() { return this.http.get<Orden[]>(`${API}/ordenes/mias`); }
  todasLasOrdenes() { return this.http.get<Orden[]>(`${API}/ordenes`); }

  // ---------- Reportes (ADMIN) ----------
  productosActivos() { return this.http.get<Producto[]>(`${API}/reportes/productos-activos`); }
  topVendidos() { return this.http.get<ProductoVendido[]>(`${API}/reportes/top-vendidos`); }
  topClientes() { return this.http.get<ClienteFrecuente[]>(`${API}/reportes/top-clientes`); }

  // ---------- Usuarios (ADMIN) ----------
  listarUsuarios() { return this.http.get<Usuario[]>(`${API}/usuarios`); }
  crearUsuario(u: { nombre: string; email: string; password: string; rol: Rol }) { return this.http.post<Usuario>(`${API}/usuarios`, u); }
  cambiarRol(id: number, rol: Rol) { return this.http.patch<Usuario>(`${API}/usuarios/${id}/rol`, { rol }); }
  cambiarEstado(id: number, activo: boolean) { return this.http.patch<Usuario>(`${API}/usuarios/${id}/estado`, { activo }); }
}