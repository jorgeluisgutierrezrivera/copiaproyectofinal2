import { createActionGroup, props } from '@ngrx/store';
import {
  CategoriaVehiculo,
  EstadoVehiculo,
  Vehiculo,
  VehiculoRequest,
} from '../../../core/models/vehiculo.model';

export const VehiculosActions = createActionGroup({
  source: 'Vehiculos',
  events: {
    Load: props<{ page: number; size: number; estado?: string; categoriaId?: string; q?: string }>(),
    'Load Success': props<{ items: Vehiculo[]; total: number }>(),
    'Load Failure': props<{ error: string }>(),
    'Load Categorias': props<Record<string, never>>(),
    'Categorias Loaded': props<{ categorias: CategoriaVehiculo[] }>(),
    Create: props<{ req: VehiculoRequest }>(),
    'Create Success': props<{ item: Vehiculo }>(),
    Update: props<{ id: string; req: VehiculoRequest }>(),
    'Update Success': props<{ item: Vehiculo }>(),
    'Dar Baja': props<{ id: string }>(),
    'Dar Baja Success': props<{ id: string }>(),
    'Cambiar Estado': props<{ id: string; estado: EstadoVehiculo }>(),
    'Cambiar Estado Success': props<{ item: Vehiculo }>(),
    'Op Failure': props<{ error: string }>(),
  },
});
