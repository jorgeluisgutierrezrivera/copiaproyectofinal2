import { createActionGroup, props } from '@ngrx/store';
import { EstadoInmueble, Inmueble, InmuebleRequest, TipoInmueble } from '../../../core/models/inmueble.model';

export const InmueblesActions = createActionGroup({
  source: 'Inmuebles',
  events: {
    Load: props<{ page: number; size: number; estado?: string; tipoId?: string; ciudad?: string; q?: string }>(),
    'Load Success': props<{ items: Inmueble[]; total: number }>(),
    'Load Failure': props<{ error: string }>(),
    'Load Tipos': props<Record<string, never>>(),
    'Tipos Loaded': props<{ tipos: TipoInmueble[] }>(),
    Create: props<{ req: InmuebleRequest }>(),
    'Create Success': props<{ item: Inmueble }>(),
    Update: props<{ id: string; req: InmuebleRequest }>(),
    'Update Success': props<{ item: Inmueble }>(),
    'Dar Baja': props<{ id: string }>(),
    'Dar Baja Success': props<{ id: string }>(),
    'Cambiar Estado': props<{ id: string; estado: EstadoInmueble }>(),
    'Cambiar Estado Success': props<{ item: Inmueble }>(),
    'Op Failure': props<{ error: string }>(),
  },
});
