import { Routes } from '@angular/router';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';
import * as notificacionesEffects from './state/notificaciones.effects';
import { notificacionesFeature } from './state/notificaciones.reducer';

export const NOTIFICACIONES_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(notificacionesFeature), provideEffects(notificacionesEffects)],
    loadComponent: () => import('./notificaciones').then((m) => m.Notificaciones),
  },
  {
    path: ':id',
    loadComponent: () => import('./notificacion-detalle').then((m) => m.NotificacionDetalle),
  },
];
