import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { catchError, map, mergeMap, of, switchMap, withLatestFrom } from 'rxjs';
import { InmueblesService } from '../data/inmuebles.service';
import { InmueblesActions } from './inmuebles.actions';
import { inmueblesFeature } from './inmuebles.reducer';

export const loadInmuebles$ = createEffect(
  (actions$ = inject(Actions), service = inject(InmueblesService)) =>
    actions$.pipe(
      ofType(InmueblesActions.load),
      switchMap(({ page, size, estado, tipoId, ciudad, q }) =>
        service.listar(page, size, estado, tipoId, ciudad, q).pipe(
          map((res) => InmueblesActions.loadSuccess({ items: res.content, total: res.totalElements })),
          catchError((err) => of(InmueblesActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const loadTipos$ = createEffect(
  (actions$ = inject(Actions), service = inject(InmueblesService)) =>
    actions$.pipe(
      ofType(InmueblesActions.loadTipos),
      switchMap(() =>
        service.listarTipos().pipe(
          map((tipos) => InmueblesActions.tiposLoaded({ tipos })),
          catchError(() => of(InmueblesActions.tiposLoaded({ tipos: [] }))),
        ),
      ),
    ),
  { functional: true },
);

export const createInmueble$ = createEffect(
  (actions$ = inject(Actions), service = inject(InmueblesService)) =>
    actions$.pipe(
      ofType(InmueblesActions.create),
      mergeMap(({ req }) =>
        service.crear(req).pipe(
          map((item) => InmueblesActions.createSuccess({ item })),
          catchError((err) => of(InmueblesActions.opFailure({ error: err?.error?.error ?? 'Error al crear' }))),
        ),
      ),
    ),
  { functional: true },
);

export const updateInmueble$ = createEffect(
  (actions$ = inject(Actions), service = inject(InmueblesService)) =>
    actions$.pipe(
      ofType(InmueblesActions.update),
      mergeMap(({ id, req }) =>
        service.actualizar(id, req).pipe(
          map((item) => InmueblesActions.updateSuccess({ item })),
          catchError((err) => of(InmueblesActions.opFailure({ error: err?.error?.error ?? 'Error al actualizar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const darBajaInmueble$ = createEffect(
  (actions$ = inject(Actions), service = inject(InmueblesService)) =>
    actions$.pipe(
      ofType(InmueblesActions.darBaja),
      mergeMap(({ id }) =>
        service.darDeBaja(id).pipe(
          map(() => InmueblesActions.darBajaSuccess({ id })),
          catchError((err) => of(InmueblesActions.opFailure({ error: err?.error?.error ?? 'Error al dar de baja' }))),
        ),
      ),
    ),
  { functional: true },
);

export const cambiarEstadoInmueble$ = createEffect(
  (actions$ = inject(Actions), service = inject(InmueblesService)) =>
    actions$.pipe(
      ofType(InmueblesActions.cambiarEstado),
      mergeMap(({ id, estado }) =>
        service.cambiarEstado(id, estado).pipe(
          map((item) => InmueblesActions.cambiarEstadoSuccess({ item })),
          catchError((err) => of(InmueblesActions.opFailure({ error: err?.error?.error ?? 'Error al cambiar estado' }))),
        ),
      ),
    ),
  { functional: true },
);

export const reloadAfterMutation$ = createEffect(
  (actions$ = inject(Actions), store = inject(Store)) =>
    actions$.pipe(
      ofType(
        InmueblesActions.createSuccess,
        InmueblesActions.updateSuccess,
        InmueblesActions.darBajaSuccess,
        InmueblesActions.cambiarEstadoSuccess,
      ),
      withLatestFrom(store.select(inmueblesFeature.selectInmueblesState)),
      map(([, s]) =>
        InmueblesActions.load({
          page: s.page,
          size: s.size,
          estado: s.estado,
          tipoId: s.tipoId,
          ciudad: s.ciudad,
          q: s.q,
        }),
      ),
    ),
  { functional: true },
);
