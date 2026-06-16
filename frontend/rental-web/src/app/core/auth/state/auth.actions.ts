import { createActionGroup, emptyProps, props } from '@ngrx/store';
import { Usuario } from '../../models/usuario.model';

export const AuthActions = createActionGroup({
  source: 'Auth',
  events: {
    'Load Profile': emptyProps(),
    'Load Profile Success': props<{ usuario: Usuario }>(),
    'Load Profile Failure': props<{ error: string }>(),
  },
});
