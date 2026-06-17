import { createFeature, createReducer, on } from '@ngrx/store';
import { Inmueble, TipoInmueble } from '../../../core/models/inmueble.model';
import { InmueblesActions } from './inmuebles.actions';

export interface InmueblesState {
  items: Inmueble[];
  tipos: TipoInmueble[];
  total: number;
  page: number;
  size: number;
  estado: string | undefined;
  tipoId: string | undefined;
  ciudad: string | undefined;
  q: string | undefined;
  loading: boolean;
  error: string | null;
}

const initialState: InmueblesState = {
  items: [],
  tipos: [],
  total: 0,
  page: 0,
  size: 20,
  estado: undefined,
  tipoId: undefined,
  ciudad: undefined,
  q: undefined,
  loading: false,
  error: null,
};

export const inmueblesFeature = createFeature({
  name: 'inmuebles',
  reducer: createReducer(
    initialState,
    on(InmueblesActions.load, (s, { page, size, estado, tipoId, ciudad, q }) => ({
      ...s,
      loading: true,
      error: null,
      page,
      size,
      estado,
      tipoId,
      ciudad,
      q,
    })),
    on(InmueblesActions.loadSuccess, (s, { items, total }) => ({ ...s, loading: false, items, total })),
    on(InmueblesActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(InmueblesActions.tiposLoaded, (s, { tipos }) => ({ ...s, tipos })),
    on(
      InmueblesActions.create,
      InmueblesActions.update,
      InmueblesActions.darBaja,
      InmueblesActions.cambiarEstado,
      (s) => ({ ...s, loading: true, error: null }),
    ),
    on(InmueblesActions.opFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
