import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { catchError, map, of, switchMap } from 'rxjs';
import { AuthApiService } from '../auth-api.service';
import { AuthActions } from './auth.actions';

export const loadProfile$ = createEffect(
  (actions$ = inject(Actions), api = inject(AuthApiService)) =>
    actions$.pipe(
      ofType(AuthActions.loadProfile),
      switchMap(() =>
        api.me().pipe(
          map((usuario) => AuthActions.loadProfileSuccess({ usuario })),
          catchError((err) =>
            of(AuthActions.loadProfileFailure({ error: err?.error?.error ?? 'No se pudo cargar el perfil' })),
          ),
        ),
      ),
    ),
  { functional: true },
);
