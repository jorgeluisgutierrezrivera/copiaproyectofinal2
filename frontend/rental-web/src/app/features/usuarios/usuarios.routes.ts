import { Routes } from '@angular/router';
import { provideState } from '@ngrx/store';
import { provideEffects } from '@ngrx/effects';
import { usuariosFeature } from './state/usuarios.reducer';
import * as usuariosEffects from './state/usuarios.effects';

export const USUARIOS_ROUTES: Routes = [
  {
    path: '',
    providers: [provideState(usuariosFeature), provideEffects(usuariosEffects)],
    loadComponent: () => import('./usuarios').then((m) => m.Usuarios),
  },
];
