import { createFeature, createReducer, on } from '@ngrx/store';
import { Pago } from '../../../core/models/pago.model';
import { PagosActions } from './pagos.actions';

export interface PagosState {
  items: Pago[];
  total: number;
  page: number;
  size: number;
  estado: string | undefined;
  clienteId: string | undefined;
  tipoOrigen: string | undefined;
  loading: boolean;
  error: string | null;
}

const initialState: PagosState = {
  items: [],
  total: 0,
  page: 0,
  size: 20,
  estado: undefined,
  clienteId: undefined,
  tipoOrigen: undefined,
  loading: false,
  error: null,
};

export const pagosFeature = createFeature({
  name: 'pagos',
  reducer: createReducer(
    initialState,
    on(PagosActions.load, (s, { page, size, estado, clienteId, tipoOrigen }) => ({
      ...s,
      loading: true,
      error: null,
      page,
      size,
      estado,
      clienteId,
      tipoOrigen,
    })),
    on(PagosActions.loadSuccess, (s, { items, total }) => ({ ...s, loading: false, items, total })),
    on(PagosActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(PagosActions.create, (s) => ({ ...s, loading: true, error: null })),
    on(PagosActions.opFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
