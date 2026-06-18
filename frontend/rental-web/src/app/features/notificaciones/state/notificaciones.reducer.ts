import { createFeature, createReducer, on } from '@ngrx/store';
import { Notificacion } from '../../../core/models/notificacion.model';
import { NotificacionesActions } from './notificaciones.actions';

export interface NotificacionesState {
  items: Notificacion[];
  total: number;
  page: number;
  size: number;
  estado: string | undefined;
  clienteId: string | undefined;
  canal: string | undefined;
  loading: boolean;
  error: string | null;
}

const initialState: NotificacionesState = {
  items: [],
  total: 0,
  page: 0,
  size: 20,
  estado: undefined,
  clienteId: undefined,
  canal: undefined,
  loading: false,
  error: null,
};

export const notificacionesFeature = createFeature({
  name: 'notificaciones',
  reducer: createReducer(
    initialState,
    on(NotificacionesActions.load, (s, { page, size, estado, clienteId, canal }) => ({
      ...s,
      loading: true,
      error: null,
      page,
      size,
      estado,
      clienteId,
      canal,
    })),
    on(NotificacionesActions.loadSuccess, (s, { items, total }) => ({ ...s, loading: false, items, total })),
    on(NotificacionesActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(NotificacionesActions.create, (s) => ({ ...s, loading: true, error: null })),
    on(NotificacionesActions.opFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
