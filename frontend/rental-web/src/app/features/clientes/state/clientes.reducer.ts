import { createFeature, createReducer, on } from '@ngrx/store';
import { Cliente } from '../../../core/models/cliente.model';
import { ClientesActions } from './clientes.actions';

export interface ClientesState {
  items: Cliente[];
  total: number;
  page: number;
  size: number;
  estado: string | undefined;
  q: string | undefined;
  loading: boolean;
  error: string | null;
}

const initialState: ClientesState = {
  items: [],
  total: 0,
  page: 0,
  size: 20,
  estado: undefined,
  q: undefined,
  loading: false,
  error: null,
};

export const clientesFeature = createFeature({
  name: 'clientes',
  reducer: createReducer(
    initialState,
    on(ClientesActions.load, (s, { page, size, estado, q }) => ({
      ...s,
      loading: true,
      error: null,
      page,
      size,
      estado,
      q,
    })),
    on(ClientesActions.loadSuccess, (s, { items, total }) => ({
      ...s,
      loading: false,
      items,
      total,
    })),
    on(ClientesActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(ClientesActions.create, ClientesActions.update, ClientesActions.darBaja, ClientesActions.listaNegra, (s) => ({
      ...s,
      loading: true,
      error: null,
    })),
    on(ClientesActions.opFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
