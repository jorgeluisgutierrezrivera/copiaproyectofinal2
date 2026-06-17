import { createActionGroup, props } from '@ngrx/store';
import { Cliente, ClienteRequest, ListaNegraRequest } from '../../../core/models/cliente.model';

export const ClientesActions = createActionGroup({
  source: 'Clientes',
  events: {
    Load: props<{ page: number; size: number; estado?: string; q?: string }>(),
    'Load Success': props<{ items: Cliente[]; total: number }>(),
    'Load Failure': props<{ error: string }>(),
    Create: props<{ req: ClienteRequest }>(),
    'Create Success': props<{ item: Cliente }>(),
    Update: props<{ id: string; req: ClienteRequest }>(),
    'Update Success': props<{ item: Cliente }>(),
    'Dar Baja': props<{ id: string }>(),
    'Dar Baja Success': props<{ id: string }>(),
    'Lista Negra': props<{ id: string; req: ListaNegraRequest }>(),
    'Lista Negra Success': props<{ item: Cliente }>(),
    'Op Failure': props<{ error: string }>(),
  },
});
