import { createActionGroup, props } from '@ngrx/store';
import { Auditoria } from '../../../core/models/auditoria.model';

export const AuditoriaActions = createActionGroup({
  source: 'Auditoria',
  events: {
    Load: props<{ page: number; size: number; tabla?: string; accion?: string }>(),
    'Load Success': props<{ items: Auditoria[]; total: number }>(),
    'Load Failure': props<{ error: string }>(),
  },
});
