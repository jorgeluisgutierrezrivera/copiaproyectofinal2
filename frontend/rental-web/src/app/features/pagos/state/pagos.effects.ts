import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { catchError, map, mergeMap, of, switchMap, withLatestFrom } from 'rxjs';
import { PagosService } from '../data/pagos.service';
import { PagosActions } from './pagos.actions';
import { pagosFeature } from './pagos.reducer';

export const loadPagos$ = createEffect(
  (actions$ = inject(Actions), service = inject(PagosService)) =>
    actions$.pipe(
      ofType(PagosActions.load),
      switchMap(({ page, size, estado, clienteId, tipoOrigen }) =>
        service.listar(page, size, estado, clienteId, tipoOrigen).pipe(
          map((res) => PagosActions.loadSuccess({ items: res.content, total: res.totalElements })),
          catchError((err) => of(PagosActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const createPago$ = createEffect(
  (actions$ = inject(Actions), service = inject(PagosService)) =>
    actions$.pipe(
      ofType(PagosActions.create),
      mergeMap(({ req }) =>
        service.registrar(req).pipe(
          map((item) => PagosActions.createSuccess({ item })),
          catchError((err) => of(PagosActions.opFailure({ error: err?.error?.error ?? 'Error al registrar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const reloadAfterMutation$ = createEffect(
  (actions$ = inject(Actions), store = inject(Store)) =>
    actions$.pipe(
      ofType(PagosActions.createSuccess),
      withLatestFrom(store.select(pagosFeature.selectPagosState)),
      map(([, s]) =>
        PagosActions.load({ page: s.page, size: s.size, estado: s.estado, clienteId: s.clienteId, tipoOrigen: s.tipoOrigen }),
      ),
    ),
  { functional: true },
);
