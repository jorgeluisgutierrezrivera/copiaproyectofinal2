import { createActionGroup, props } from '@ngrx/store';
import { Pago, PagoRequest } from '../../../core/models/pago.model';

export const PagosActions = createActionGroup({
  source: 'Pagos',
  events: {
    Load: props<{ page: number; size: number; estado?: string; clienteId?: string; tipoOrigen?: string }>(),
    'Load Success': props<{ items: Pago[]; total: number }>(),
    'Load Failure': props<{ error: string }>(),
    Create: props<{ req: PagoRequest }>(),
    'Create Success': props<{ item: Pago }>(),
    'Op Failure': props<{ error: string }>(),
  },
});
