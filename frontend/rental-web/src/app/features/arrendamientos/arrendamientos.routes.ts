import { Routes } from '@angular/router';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';
import * as arrendamientosEffects from './state/arrendamientos.effects';
import { arrendamientosFeature } from './state/arrendamientos.reducer';

export const ARRENDAMIENTOS_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(arrendamientosFeature), provideEffects(arrendamientosEffects)],
    loadComponent: () => import('./arrendamientos').then((m) => m.Arrendamientos),
  },
  {
    path: ':id',
    loadComponent: () => import('./arrendamiento-detalle').then((m) => m.ArrendamientoDetalle),
  },
];
