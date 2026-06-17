import { Routes } from '@angular/router';
import { provideState } from '@ngrx/store';
import { provideEffects } from '@ngrx/effects';
import { vehiculosFeature } from './state/vehiculos.reducer';
import * as vehiculosEffects from './state/vehiculos.effects';

export const VEHICULOS_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(vehiculosFeature), provideEffects(vehiculosEffects)],
    loadComponent: () => import('./vehiculos').then((m) => m.Vehiculos),
  },
  {
    path: 'categorias',
    loadComponent: () => import('./categorias').then((m) => m.Categorias),
  },
  {
    path: ':id',
    loadComponent: () => import('./vehiculo-detalle').then((m) => m.VehiculoDetalle),
  },
];
