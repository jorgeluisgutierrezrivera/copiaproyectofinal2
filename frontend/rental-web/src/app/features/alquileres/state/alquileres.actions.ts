import { createActionGroup, props } from '@ngrx/store';
import { Alquiler, ReservaRequest } from '../../../core/models/alquiler.model';

export const AlquileresActions = createActionGroup({
  source: 'Alquileres',
  events: {
    Load: props<{ page: number; size: number; estado?: string; clienteId?: string; vehiculoId?: string }>(),
    'Load Success': props<{ items: Alquiler[]; total: number }>(),
    'Load Failure': props<{ error: string }>(),
    Create: props<{ req: ReservaRequest }>(),
    'Create Success': props<{ item: Alquiler }>(),
    'Op Failure': props<{ error: string }>(),
  },
});
