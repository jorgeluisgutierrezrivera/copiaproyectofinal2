import { createFeature, createReducer, on } from '@ngrx/store';
import { Usuario } from '../../models/usuario.model';
import { AuthActions } from './auth.actions';

export interface AuthState {
  usuario: Usuario | null;
  permisos: string[];
  loading: boolean;
  error: string | null;
}

const initialState: AuthState = {
  usuario: null,
  permisos: [],
  loading: false,
  error: null,
};

export const authFeature = createFeature({
  name: 'auth',
  reducer: createReducer(
    initialState,
    on(AuthActions.loadProfile, (s) => ({ ...s, loading: true, error: null })),
    on(AuthActions.loadProfileSuccess, (s, { usuario }) => ({
      ...s,
      loading: false,
      usuario,
      permisos: usuario.permisos ?? [],
    })),
    on(AuthActions.loadProfileFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
