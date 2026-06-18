import { createFeature, createReducer, on } from '@ngrx/store';
import { Arrendamiento } from '../../../core/models/arrendamiento.model';
import { ArrendamientosActions } from './arrendamientos.actions';

export interface ArrendamientosState {
  items: Arrendamiento[];
  total: number;
  page: number;
  size: number;
  estado: string | undefined;
  clienteId: string | undefined;
  inmuebleId: string | undefined;
  loading: boolean;
  error: string | null;
}

const initialState: ArrendamientosState = {
  items: [],
  total: 0,
  page: 0,
  size: 20,
  estado: undefined,
  clienteId: undefined,
  inmuebleId: undefined,
  loading: false,
  error: null,
};

export const arrendamientosFeature = createFeature({
  name: 'arrendamientos',
  reducer: createReducer(
    initialState,
    on(ArrendamientosActions.load, (s, { page, size, estado, clienteId, inmuebleId }) => ({
      ...s,
      loading: true,
      error: null,
      page,
      size,
      estado,
      clienteId,
      inmuebleId,
    })),
    on(ArrendamientosActions.loadSuccess, (s, { items, total }) => ({ ...s, loading: false, items, total })),
    on(ArrendamientosActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(ArrendamientosActions.create, (s) => ({ ...s, loading: true, error: null })),
    on(ArrendamientosActions.opFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
