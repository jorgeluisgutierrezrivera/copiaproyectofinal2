import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { catchError, map, mergeMap, of, switchMap, withLatestFrom } from 'rxjs';
import { VehiculosService } from '../data/vehiculos.service';
import { VehiculosActions } from './vehiculos.actions';
import { vehiculosFeature } from './vehiculos.reducer';

export const loadVehiculos$ = createEffect(
  (actions$ = inject(Actions), service = inject(VehiculosService)) =>
    actions$.pipe(
      ofType(VehiculosActions.load),
      switchMap(({ page, size, estado, categoriaId, q }) =>
        service.listar(page, size, estado, categoriaId, q).pipe(
          map((res) => VehiculosActions.loadSuccess({ items: res.content, total: res.totalElements })),
          catchError((err) => of(VehiculosActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const loadCategorias$ = createEffect(
  (actions$ = inject(Actions), service = inject(VehiculosService)) =>
    actions$.pipe(
      ofType(VehiculosActions.loadCategorias),
      switchMap(() =>
        service.listarCategorias().pipe(
          map((categorias) => VehiculosActions.categoriasLoaded({ categorias })),
          catchError(() => of(VehiculosActions.categoriasLoaded({ categorias: [] }))),
        ),
      ),
    ),
  { functional: true },
);

export const createVehiculo$ = createEffect(
  (actions$ = inject(Actions), service = inject(VehiculosService)) =>
    actions$.pipe(
      ofType(VehiculosActions.create),
      mergeMap(({ req }) =>
        service.crear(req).pipe(
          map((item) => VehiculosActions.createSuccess({ item })),
          catchError((err) => of(VehiculosActions.opFailure({ error: err?.error?.error ?? 'Error al crear' }))),
        ),
      ),
    ),
  { functional: true },
);

export const updateVehiculo$ = createEffect(
  (actions$ = inject(Actions), service = inject(VehiculosService)) =>
    actions$.pipe(
      ofType(VehiculosActions.update),
      mergeMap(({ id, req }) =>
        service.actualizar(id, req).pipe(
          map((item) => VehiculosActions.updateSuccess({ item })),
          catchError((err) => of(VehiculosActions.opFailure({ error: err?.error?.error ?? 'Error al actualizar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const darBajaVehiculo$ = createEffect(
  (actions$ = inject(Actions), service = inject(VehiculosService)) =>
    actions$.pipe(
      ofType(VehiculosActions.darBaja),
      mergeMap(({ id }) =>
        service.darDeBaja(id).pipe(
          map(() => VehiculosActions.darBajaSuccess({ id })),
          catchError((err) => of(VehiculosActions.opFailure({ error: err?.error?.error ?? 'Error al dar de baja' }))),
        ),
      ),
    ),
  { functional: true },
);

export const cambiarEstadoVehiculo$ = createEffect(
  (actions$ = inject(Actions), service = inject(VehiculosService)) =>
    actions$.pipe(
      ofType(VehiculosActions.cambiarEstado),
      mergeMap(({ id, estado }) =>
        service.cambiarEstado(id, estado).pipe(
          map((item) => VehiculosActions.cambiarEstadoSuccess({ item })),
          catchError((err) => of(VehiculosActions.opFailure({ error: err?.error?.error ?? 'Error al cambiar estado' }))),
        ),
      ),
    ),
  { functional: true },
);

export const reloadAfterMutation$ = createEffect(
  (actions$ = inject(Actions), store = inject(Store)) =>
    actions$.pipe(
      ofType(
        VehiculosActions.createSuccess,
        VehiculosActions.updateSuccess,
        VehiculosActions.darBajaSuccess,
        VehiculosActions.cambiarEstadoSuccess,
      ),
      withLatestFrom(store.select(vehiculosFeature.selectVehiculosState)),
      map(([, s]) =>
        VehiculosActions.load({ page: s.page, size: s.size, estado: s.estado, categoriaId: s.categoriaId, q: s.q }),
      ),
    ),
  { functional: true },
);
