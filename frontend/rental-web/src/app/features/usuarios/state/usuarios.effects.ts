import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { catchError, map, mergeMap, of, switchMap } from 'rxjs';
import { AuthApiService } from '../../../core/auth/auth-api.service';
import { UsuariosActions } from './usuarios.actions';

export const loadUsuarios$ = createEffect(
  (actions$ = inject(Actions), api = inject(AuthApiService)) =>
    actions$.pipe(
      ofType(UsuariosActions.load),
      switchMap(() =>
        api.listarUsuarios().pipe(
          map((page) => UsuariosActions.loadSuccess({ items: page.content })),
          catchError((err) =>
            of(UsuariosActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' })),
          ),
        ),
      ),
    ),
  { functional: true },
);

export const loadRoles$ = createEffect(
  (actions$ = inject(Actions), api = inject(AuthApiService)) =>
    actions$.pipe(
      ofType(UsuariosActions.loadRoles),
      switchMap(() =>
        api.listarRoles().pipe(
          map((roles) => UsuariosActions.rolesLoaded({ roles })),
          catchError(() => of(UsuariosActions.rolesLoaded({ roles: [] }))),
        ),
      ),
    ),
  { functional: true },
);

export const updateUsuario$ = createEffect(
  (actions$ = inject(Actions), api = inject(AuthApiService)) =>
    actions$.pipe(
      ofType(UsuariosActions.update),
      mergeMap(({ id, cambios }) =>
        api.actualizarUsuario(id, cambios).pipe(
          map((item) => UsuariosActions.updateSuccess({ item })),
          catchError((err) =>
            of(UsuariosActions.updateFailure({ error: err?.error?.error ?? 'Error al actualizar' })),
          ),
        ),
      ),
    ),
  { functional: true },
);
