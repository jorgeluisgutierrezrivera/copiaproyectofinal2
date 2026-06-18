import { createActionGroup, props } from '@ngrx/store';
import { Arrendamiento, ArrendamientoRequest } from '../../../core/models/arrendamiento.model';

export const ArrendamientosActions = createActionGroup({
  source: 'Arrendamientos',
  events: {
    Load: props<{ page: number; size: number; estado?: string; clienteId?: string; inmuebleId?: string }>(),
    'Load Success': props<{ items: Arrendamiento[]; total: number }>(),
    'Load Failure': props<{ error: string }>(),
    Create: props<{ req: ArrendamientoRequest }>(),
    'Create Success': props<{ item: Arrendamiento }>(),
    'Op Failure': props<{ error: string }>(),
  },
});
