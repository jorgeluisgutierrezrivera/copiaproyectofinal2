import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { catchError, map, mergeMap, of, switchMap, withLatestFrom } from 'rxjs';
import { ArrendamientosService } from '../data/arrendamientos.service';
import { ArrendamientosActions } from './arrendamientos.actions';
import { arrendamientosFeature } from './arrendamientos.reducer';

export const loadArrendamientos$ = createEffect(
  (actions$ = inject(Actions), service = inject(ArrendamientosService)) =>
    actions$.pipe(
      ofType(ArrendamientosActions.load),
      switchMap(({ page, size, estado, clienteId, inmuebleId }) =>
        service.listar(page, size, estado, clienteId, inmuebleId).pipe(
          map((res) => ArrendamientosActions.loadSuccess({ items: res.content, total: res.totalElements })),
          catchError((err) => of(ArrendamientosActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const createArrendamiento$ = createEffect(
  (actions$ = inject(Actions), service = inject(ArrendamientosService)) =>
    actions$.pipe(
      ofType(ArrendamientosActions.create),
      mergeMap(({ req }) =>
        service.crear(req).pipe(
          map((item) => ArrendamientosActions.createSuccess({ item })),
          catchError((err) => of(ArrendamientosActions.opFailure({ error: err?.error?.error ?? 'Error al crear' }))),
        ),
      ),
    ),
  { functional: true },
);

export const reloadAfterMutation$ = createEffect(
  (actions$ = inject(Actions), store = inject(Store)) =>
    actions$.pipe(
      ofType(ArrendamientosActions.createSuccess),
      withLatestFrom(store.select(arrendamientosFeature.selectArrendamientosState)),
      map(([, s]) =>
        ArrendamientosActions.load({
          page: s.page,
          size: s.size,
          estado: s.estado,
          clienteId: s.clienteId,
          inmuebleId: s.inmuebleId,
        }),
      ),
    ),
  { functional: true },
);
