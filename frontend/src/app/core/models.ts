export const API = 'http://localhost:8080/api';

export type Rol = 'ADMIN' | 'CLIENTE';

export interface Usuario { id: number; nombre: string; email: string; rol: Rol; activo: boolean; }
export interface LoginResponse { token: string; tipo: string; expiraEnMinutos: number; usuario: Usuario; }

export interface Producto {
  id: number; nombre: string; descripcion: string; categoria: string;
  precio: number; activo: boolean; stock: number;
}
export interface ProductoRequest { nombre: string; descripcion: string; categoria: string; precio: number; stock: number; }

export interface ItemOrden { productoId: number; cantidad: number; }
export interface DetalleOrden { productoId: number; producto: string; cantidad: number; precioUnitario: number; subtotal: number; }
export interface Orden {
  id: number; usuarioId: number; cliente: string; fecha: string; aleatoria: boolean;
  subtotal: number; porcentajeDescuento: number; valorDescuento: number; total: number;
  detalles: DetalleOrden[];
}

export interface ProductoVendido { productoId: number; nombre: string; unidadesVendidas: number; valorVendido: number; }
export interface ClienteFrecuente { usuarioId: number; nombre: string; email: string; cantidadOrdenes: number; totalComprado: number; }

// Convierte los errores del backend ({error} o {errores: [...]}) en un texto para mostrar
export function mensajeError(e: any): string {
  const body = e?.error;
  if (body?.errores) return body.errores.join(' · ');
  if (body?.error) return body.error;
  if (e?.status === 0) return 'No hay conexión con el servidor. ¿Está corriendo el backend?';
  if (e?.status === 403) return 'No tienes permiso para esta acción';
  return 'Ocurrió un error inesperado';
}