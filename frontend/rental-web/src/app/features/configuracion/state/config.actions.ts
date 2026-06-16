import { createActionGroup, emptyProps, props } from '@ngrx/store';
import { Configuracion, ConfiguracionUpdate } from '../../../core/models/configuracion.model';

export const ConfigActions = createActionGroup({
  source: 'Configuración',
  events: {
    Load: emptyProps(),
    'Load Success': props<{ items: Configuracion[] }>(),
    'Load Failure': props<{ error: string }>(),
    Update: props<{ clave: string; cambios: ConfiguracionUpdate }>(),
    'Update Success': props<{ item: Configuracion }>(),
    'Update Failure': props<{ error: string }>(),
  },
});
