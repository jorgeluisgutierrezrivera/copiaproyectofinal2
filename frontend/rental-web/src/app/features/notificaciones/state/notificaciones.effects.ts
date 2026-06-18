import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { catchError, map, mergeMap, of, switchMap, withLatestFrom } from 'rxjs';
import { NotificacionesService } from '../data/notificaciones.service';
import { NotificacionesActions } from './notificaciones.actions';
import { notificacionesFeature } from './notificaciones.reducer';

export const loadNotificaciones$ = createEffect(
  (actions$ = inject(Actions), service = inject(NotificacionesService)) =>
    actions$.pipe(
      ofType(NotificacionesActions.load),
      switchMap(({ page, size, estado, clienteId, canal }) =>
        service.listar(page, size, estado, clienteId, canal).pipe(
          map((res) => NotificacionesActions.loadSuccess({ items: res.content, total: res.totalElements })),
          catchError((err) => of(NotificacionesActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const createNotificacion$ = createEffect(
  (actions$ = inject(Actions), service = inject(NotificacionesService)) =>
    actions$.pipe(
      ofType(NotificacionesActions.create),
      mergeMap(({ req }) =>
        service.registrar(req).pipe(
          map((item) => NotificacionesActions.createSuccess({ item })),
          catchError((err) => of(NotificacionesActions.opFailure({ error: err?.error?.error ?? 'Error al registrar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const reloadAfterMutation$ = createEffect(
  (actions$ = inject(Actions), store = inject(Store)) =>
    actions$.pipe(
      ofType(NotificacionesActions.createSuccess),
      withLatestFrom(store.select(notificacionesFeature.selectNotificacionesState)),
      map(([, s]) =>
        NotificacionesActions.load({ page: s.page, size: s.size, estado: s.estado, clienteId: s.clienteId, canal: s.canal }),
      ),
    ),
  { functional: true },
);
