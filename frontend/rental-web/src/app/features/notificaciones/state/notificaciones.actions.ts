import { createActionGroup, props } from '@ngrx/store';
import { Notificacion, NotificacionRequest } from '../../../core/models/notificacion.model';

export const NotificacionesActions = createActionGroup({
  source: 'Notificaciones',
  events: {
    Load: props<{ page: number; size: number; estado?: string; clienteId?: string; canal?: string }>(),
    'Load Success': props<{ items: Notificacion[]; total: number }>(),
    'Load Failure': props<{ error: string }>(),
    Create: props<{ req: NotificacionRequest }>(),
    'Create Success': props<{ item: Notificacion }>(),
    'Op Failure': props<{ error: string }>(),
  },
});
