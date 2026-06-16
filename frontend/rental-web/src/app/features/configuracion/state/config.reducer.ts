import { createFeature, createReducer, on } from '@ngrx/store';
import { Configuracion } from '../../../core/models/configuracion.model';
import { ConfigActions } from './config.actions';

export interface ConfigState {
  items: Configuracion[];
  loading: boolean;
  error: string | null;
}

const initialState: ConfigState = {
  items: [],
  loading: false,
  error: null,
};

export const configFeature = createFeature({
  name: 'configuracion',
  reducer: createReducer(
    initialState,
    on(ConfigActions.load, (s) => ({ ...s, loading: true, error: null })),
    on(ConfigActions.loadSuccess, (s, { items }) => ({ ...s, loading: false, items })),
    on(ConfigActions.loadFailure, (s, { error }) => ({ ...s, loading: false, error })),
    on(ConfigActions.update, (s) => ({ ...s, loading: true, error: null })),
    on(ConfigActions.updateSuccess, (s, { item }) => ({
      ...s,
      loading: false,
      items: s.items.map((i) => (i.clave === item.clave ? item : i)),
    })),
    on(ConfigActions.updateFailure, (s, { error }) => ({ ...s, loading: false, error })),
  ),
});
