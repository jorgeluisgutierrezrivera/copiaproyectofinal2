import { createFeature, createReducer, on } from '@ngrx/store';
import { CategoriaVehiculo, Vehiculo } from '../../../core/models/vehiculo.model';
import { VehiculosActions } from './vehiculos.actions';

export interface VehiculosState {
  items: Vehiculo[];
  categorias: CategoriaVehiculo[];
  total: number;
  page: number;
  size: number;
  estado: string | undefined;
  categoriaId: string | undefined;
  q: string | undefined;
  loading: boolean;
  error: string | null;
}

const initialState: VehiculosState = {
  items: [],
  categorias: [],
  total: 0,
  page: 0,
  size: 20,
  estado: undefined,
  categoriaId: undefined,
  q: undefined,
  loading: false,
  error: null,
};

export const vehiculosFeature = createFeature({
  name: 'vehiculos',
  reducer: createReducer(
    initialState,
    on(VehiculosActions.load, (s, { page, size, estado, categoriaId, q }) => ({
      ...s,
      loading: true,
      error: null,
      page,
      size,
      estado,
      categoriaId,
      q,
    })),
    on(VehiculosActions.loadSuccess, (s, { items, total }) => ({ ...s, loading: false, items, total })),
    on(VehiculosActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(VehiculosActions.categoriasLoaded, (s, { categorias }) => ({ ...s, categorias })),
    on(
      VehiculosActions.create,
      VehiculosActions.update,
      VehiculosActions.darBaja,
      VehiculosActions.cambiarEstado,
      (s) => ({ ...s, loading: true, error: null }),
    ),
    on(VehiculosActions.opFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
