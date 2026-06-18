import { Routes } from '@angular/router';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';
import * as pagosEffects from './state/pagos.effects';
import { pagosFeature } from './state/pagos.reducer';

export const PAGOS_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(pagosFeature), provideEffects(pagosEffects)],
    loadComponent: () => import('./pagos').then((m) => m.Pagos),
  },
  {
    path: ':id',
    loadComponent: () => import('./pago-detalle').then((m) => m.PagoDetalle),
  },
];
