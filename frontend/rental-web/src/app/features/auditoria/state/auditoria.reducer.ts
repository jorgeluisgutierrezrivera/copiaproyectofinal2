import { createFeature, createReducer, on } from '@ngrx/store';
import { Auditoria } from '../../../core/models/auditoria.model';
import { AuditoriaActions } from './auditoria.actions';

export interface AuditoriaState {
  items: Auditoria[];
  total: number;
  page: number;
  size: number;
  tabla: string | undefined;
  accion: string | undefined;
  loading: boolean;
  error: string | null;
}

const initialState: AuditoriaState = {
  items: [],
  total: 0,
  page: 0,
  size: 20,
  tabla: undefined,
  accion: undefined,
  loading: false,
  error: null,
};

export const auditoriaFeature = createFeature({
  name: 'auditoria',
  reducer: createReducer(
    initialState,
    on(AuditoriaActions.load, (s, { page, size, tabla, accion }) => ({
      ...s,
      loading: true,
      error: null,
      page,
      size,
      tabla,
      accion,
    })),
    on(AuditoriaActions.loadSuccess, (s, { items, total }) => ({ ...s, loading: false, items, total })),
    on(AuditoriaActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
