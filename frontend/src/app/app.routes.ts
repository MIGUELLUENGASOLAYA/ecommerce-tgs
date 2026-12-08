import { Routes } from '@angular/router';
import { LoginPage } from './pages/login.page';
import { CatalogoPage } from './pages/catalogo.page';
import { MisOrdenesPage } from './pages/mis-ordenes.page';
import { authGuard } from './core/guards';

export const routes: Routes = [
  { path: 'login', component: LoginPage },
  { path: 'catalogo', component: CatalogoPage },                                  // público
  { path: 'mis-ordenes', component: MisOrdenesPage, canActivate: [authGuard] },   // requiere login
  { path: '', redirectTo: 'catalogo', pathMatch: 'full' },
  { path: '**', redirectTo: 'catalogo' },
];