import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { catchError, map, mergeMap, of, switchMap, withLatestFrom } from 'rxjs';
import { AlquileresService } from '../data/alquileres.service';
import { AlquileresActions } from './alquileres.actions';
import { alquileresFeature } from './alquileres.reducer';

export const loadAlquileres$ = createEffect(
  (actions$ = inject(Actions), service = inject(AlquileresService)) =>
    actions$.pipe(
      ofType(AlquileresActions.load),
      switchMap(({ page, size, estado, clienteId, vehiculoId }) =>
        service.listar(page, size, estado, clienteId, vehiculoId).pipe(
          map((res) => AlquileresActions.loadSuccess({ items: res.content, total: res.totalElements })),
          catchError((err) => of(AlquileresActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const createAlquiler$ = createEffect(
  (actions$ = inject(Actions), service = inject(AlquileresService)) =>
    actions$.pipe(
      ofType(AlquileresActions.create),
      mergeMap(({ req }) =>
        service.crear(req).pipe(
          map((item) => AlquileresActions.createSuccess({ item })),
          catchError((err) => of(AlquileresActions.opFailure({ error: err?.error?.error ?? 'Error al reservar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const reloadAfterMutation$ = createEffect(
  (actions$ = inject(Actions), store = inject(Store)) =>
    actions$.pipe(
      ofType(AlquileresActions.createSuccess),
      withLatestFrom(store.select(alquileresFeature.selectAlquileresState)),
      map(([, s]) =>
        AlquileresActions.load({
          page: s.page,
          size: s.size,
          estado: s.estado,
          clienteId: s.clienteId,
          vehiculoId: s.vehiculoId,
        }),
      ),
    ),
  { functional: true },
);
