import { createFeature, createReducer, on } from '@ngrx/store';
import { Rol, Usuario } from '../../../core/models/usuario.model';
import { UsuariosActions } from './usuarios.actions';

export interface UsuariosState {
  items: Usuario[];
  roles: Rol[];
  loading: boolean;
  error: string | null;
}

const initialState: UsuariosState = {
  items: [],
  roles: [],
  loading: false,
  error: null,
};

export const usuariosFeature = createFeature({
  name: 'usuarios',
  reducer: createReducer(
    initialState,
    on(UsuariosActions.load, (s) => ({ ...s, loading: true, error: null })),
    on(UsuariosActions.loadSuccess, (s, { items }) => ({ ...s, loading: false, items })),
    on(UsuariosActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(UsuariosActions.rolesLoaded, (s, { roles }) => ({ ...s, roles })),
    on(UsuariosActions.update, (s) => ({ ...s, loading: true, error: null })),
    on(UsuariosActions.updateSuccess, (s, { item }) => ({
      ...s,
      loading: false,
      items: s.items.map((u) => (u.id === item.id ? item : u)),
    })),
    on(UsuariosActions.updateFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
