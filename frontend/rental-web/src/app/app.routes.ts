import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { rolGuard } from './core/auth/role.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'inicio' },
  {
    path: 'inicio',
    canActivate: [authGuard],
    loadComponent: () => import('./features/inicio/inicio').then((m) => m.Inicio),
  },
  {
    path: 'configuracion',
    canActivate: [authGuard],
    loadChildren: () =>
      import('./features/configuracion/configuracion.routes').then((m) => m.CONFIGURACION_ROUTES),
  },
  {
    path: 'usuarios',
    canActivate: [authGuard, rolGuard('admin', 'super_admin')],
    loadChildren: () =>
      import('./features/usuarios/usuarios.routes').then((m) => m.USUARIOS_ROUTES),
  },
  {
    path: 'clientes',
    canActivate: [authGuard],
    loadChildren: () => import('./features/clientes/clientes.routes').then((m) => m.CLIENTES_ROUTES),
  },
  {
    path: 'vehiculos',
    canActivate: [authGuard],
    loadChildren: () => import('./features/vehiculos/vehiculos.routes').then((m) => m.VEHICULOS_ROUTES),
  },
  {
    path: 'alquileres',
    canActivate: [authGuard],
    loadChildren: () => import('./features/alquileres/alquileres.routes').then((m) => m.ALQUILERES_ROUTES),
  },
  {
    path: 'inmuebles',
    canActivate: [authGuard],
    loadChildren: () => import('./features/inmuebles/inmuebles.routes').then((m) => m.INMUEBLES_ROUTES),
  },
  {
    path: 'arrendamientos',
    canActivate: [authGuard],
    loadChildren: () =>
      import('./features/arrendamientos/arrendamientos.routes').then((m) => m.ARRENDAMIENTOS_ROUTES),
  },
  {
    path: 'pagos',
    canActivate: [authGuard],
    loadChildren: () => import('./features/pagos/pagos.routes').then((m) => m.PAGOS_ROUTES),
  },
  {
    path: 'notificaciones',
    canActivate: [authGuard, rolGuard('admin', 'super_admin', 'supervisor', 'agente_cobranzas')],
    loadChildren: () =>
      import('./features/notificaciones/notificaciones.routes').then((m) => m.NOTIFICACIONES_ROUTES),
  },
  {
    path: 'auditoria',
    canActivate: [authGuard, rolGuard('admin', 'super_admin', 'supervisor')],
    loadChildren: () => import('./features/auditoria/auditoria.routes').then((m) => m.AUDITORIA_ROUTES),
  },
  {
    path: 'dashboard',
    canActivate: [authGuard, rolGuard('admin', 'super_admin', 'supervisor')],
    loadChildren: () => import('./features/dashboard/dashboard.routes').then((m) => m.DASHBOARD_ROUTES),
  },
  // Los demás features de negocio (clientes, vehiculos, ...) se añaden con lazy loading
  // a medida que cada módulo entra.
  { path: '**', redirectTo: 'inicio' },
];
