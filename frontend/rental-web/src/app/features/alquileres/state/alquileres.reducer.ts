import { createFeature, createReducer, on } from '@ngrx/store';
import { Alquiler } from '../../../core/models/alquiler.model';
import { AlquileresActions } from './alquileres.actions';

export interface AlquileresState {
  items: Alquiler[];
  total: number;
  page: number;
  size: number;
  estado: string | undefined;
  clienteId: string | undefined;
  vehiculoId: string | undefined;
  loading: boolean;
  error: string | null;
}

const initialState: AlquileresState = {
  items: [],
  total: 0,
  page: 0,
  size: 20,
  estado: undefined,
  clienteId: undefined,
  vehiculoId: undefined,
  loading: false,
  error: null,
};

export const alquileresFeature = createFeature({
  name: 'alquileres',
  reducer: createReducer(
    initialState,
    on(AlquileresActions.load, (s, { page, size, estado, clienteId, vehiculoId }) => ({
      ...s,
      loading: true,
      error: null,
      page,
      size,
      estado,
      clienteId,
      vehiculoId,
    })),
    on(AlquileresActions.loadSuccess, (s, { items, total }) => ({ ...s, loading: false, items, total })),
    on(AlquileresActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(AlquileresActions.create, (s) => ({ ...s, loading: true, error: null })),
    on(AlquileresActions.opFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
