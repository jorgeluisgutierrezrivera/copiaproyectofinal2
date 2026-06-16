import { Routes } from '@angular/router';
import { provideState } from '@ngrx/store';
import { provideEffects } from '@ngrx/effects';
import { configFeature } from './state/config.reducer';
import * as configEffects from './state/config.effects';

export const CONFIGURACION_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(configFeature), provideEffects(configEffects)],
    loadComponent: () => import('./configuracion').then((m) => m.Configuracion),
  },
];
