import { Routes } from '@angular/router';
import { provideState } from '@ngrx/store';
import { provideEffects } from '@ngrx/effects';
import { clientesFeature } from './state/clientes.reducer';
import * as clientesEffects from './state/clientes.effects';

export const CLIENTES_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(clientesFeature), provideEffects(clientesEffects)],
    loadComponent: () => import('./clientes').then((m) => m.Clientes),
  },
  {
    path: ':id',
    loadComponent: () => import('./cliente-detalle').then((m) => m.ClienteDetalle),
  },
];
