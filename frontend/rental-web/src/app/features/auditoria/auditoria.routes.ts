import { Routes } from '@angular/router';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';
import * as auditoriaEffects from './state/auditoria.effects';
import { auditoriaFeature } from './state/auditoria.reducer';

export const AUDITORIA_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(auditoriaFeature), provideEffects(auditoriaEffects)],
    loadComponent: () => import('./auditoria').then((m) => m.Auditoria),
  },
  {
    path: ':id',
    loadComponent: () => import('./auditoria-detalle').then((m) => m.AuditoriaDetalle),
  },
];
