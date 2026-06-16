import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'inicio' },
  {
    path: 'inicio',
    canActivate: [authGuard],
    loadComponent: () => import('./features/inicio/inicio').then((m) => m.Inicio),
  },
  // Los features de negocio (clientes, vehiculos, ...) se añaden con lazy loading
  // a medida que cada módulo entra.
  { path: '**', redirectTo: 'inicio' },
];
