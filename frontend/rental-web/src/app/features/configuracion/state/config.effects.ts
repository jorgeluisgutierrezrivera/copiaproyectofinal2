import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { catchError, map, mergeMap, of, switchMap } from 'rxjs';
import { ConfigService } from '../data/config.service';
import { ConfigActions } from './config.actions';

export const loadConfig$ = createEffect(
  (actions$ = inject(Actions), service = inject(ConfigService)) =>
    actions$.pipe(
      ofType(ConfigActions.load),
      switchMap(() =>
        service.listar().pipe(
          map((page) => ConfigActions.loadSuccess({ items: page.content })),
          catchError((err) =>
            of(ConfigActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' })),
          ),
        ),
      ),
    ),
  { functional: true },
);

export const updateConfig$ = createEffect(
  (actions$ = inject(Actions), service = inject(ConfigService)) =>
    actions$.pipe(
      ofType(ConfigActions.update),
      mergeMap(({ clave, cambios }) =>
        service.actualizar(clave, cambios).pipe(
          map((item) => ConfigActions.updateSuccess({ item })),
          catchError((err) =>
            of(ConfigActions.updateFailure({ error: err?.error?.error ?? 'Error al actualizar' })),
          ),
        ),
      ),
    ),
  { functional: true },
);
