import { Routes } from '@angular/router';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';
import * as inmueblesEffects from './state/inmuebles.effects';
import { inmueblesFeature } from './state/inmuebles.reducer';

export const INMUEBLES_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(inmueblesFeature), provideEffects(inmueblesEffects)],
    loadComponent: () => import('./inmuebles').then((m) => m.Inmuebles),
  },
  {
    path: 'tipos',
    loadComponent: () => import('./tipos').then((m) => m.Tipos),
  },
  {
    path: ':id',
    loadComponent: () => import('./inmueble-detalle').then((m) => m.InmuebleDetalle),
  },
];
