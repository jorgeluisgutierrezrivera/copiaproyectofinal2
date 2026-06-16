import { createActionGroup, emptyProps, props } from '@ngrx/store';
import { Rol, Usuario, UsuarioUpdate } from '../../../core/models/usuario.model';

export const UsuariosActions = createActionGroup({
  source: 'Usuarios',
  events: {
    Load: emptyProps(),
    'Load Success': props<{ items: Usuario[] }>(),
    'Load Failure': props<{ error: string }>(),
    'Load Roles': emptyProps(),
    'Roles Loaded': props<{ roles: Rol[] }>(),
    Update: props<{ id: string; cambios: UsuarioUpdate }>(),
    'Update Success': props<{ item: Usuario }>(),
    'Update Failure': props<{ error: string }>(),
  },
});
