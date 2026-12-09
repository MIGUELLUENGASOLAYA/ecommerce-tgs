import { Routes } from '@angular/router';
import { LoginPage } from './pages/login.page';
import { CatalogoPage } from './pages/catalogo.page';
import { MisOrdenesPage } from './pages/mis-ordenes.page';
import { AdminProductosPage } from './pages/admin-productos.page';
import { UsuariosPage } from './pages/usuarios.page';
import { ReportesPage } from './pages/reportes.page';
import { adminGuard, authGuard } from './core/guards';

export const routes: Routes = [
  { path: 'login', component: LoginPage },
  { path: 'catalogo', component: CatalogoPage },
  { path: 'mis-ordenes', component: MisOrdenesPage, canActivate: [authGuard] },
  { path: 'admin/productos', component: AdminProductosPage, canActivate: [authGuard, adminGuard] },
  { path: 'admin/usuarios', component: UsuariosPage, canActivate: [authGuard, adminGuard] },
  { path: 'admin/reportes', component: ReportesPage, canActivate: [authGuard, adminGuard] },
  { path: '', redirectTo: 'catalogo', pathMatch: 'full' },
  { path: '**', redirectTo: 'catalogo' },
];