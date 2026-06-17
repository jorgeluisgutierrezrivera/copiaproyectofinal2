import { Routes } from '@angular/router';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';
import * as alquileresEffects from './state/alquileres.effects';
import { alquileresFeature } from './state/alquileres.reducer';

export const ALQUILERES_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(alquileresFeature), provideEffects(alquileresEffects)],
    loadComponent: () => import('./alquileres').then((m) => m.Alquileres),
  },
  {
    path: ':id',
    loadComponent: () => import('./alquiler-detalle').then((m) => m.AlquilerDetalle),
  },
];
