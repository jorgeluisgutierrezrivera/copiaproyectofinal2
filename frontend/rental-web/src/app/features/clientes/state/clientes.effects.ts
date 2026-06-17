import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { catchError, map, mergeMap, of, switchMap, withLatestFrom } from 'rxjs';
import { ClientesService } from '../data/clientes.service';
import { ClientesActions } from './clientes.actions';
import { clientesFeature } from './clientes.reducer';

export const loadClientes$ = createEffect(
  (actions$ = inject(Actions), service = inject(ClientesService)) =>
    actions$.pipe(
      ofType(ClientesActions.load),
      switchMap(({ page, size, estado, q }) =>
        service.listar(page, size, estado, q).pipe(
          map((res) => ClientesActions.loadSuccess({ items: res.content, total: res.totalElements })),
          catchError((err) =>
            of(ClientesActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' })),
          ),
        ),
      ),
    ),
  { functional: true },
);

export const createCliente$ = createEffect(
  (actions$ = inject(Actions), service = inject(ClientesService)) =>
    actions$.pipe(
      ofType(ClientesActions.create),
      mergeMap(({ req }) =>
        service.crear(req).pipe(
          map((item) => ClientesActions.createSuccess({ item })),
          catchError((err) => of(ClientesActions.opFailure({ error: err?.error?.error ?? 'Error al crear' }))),
        ),
      ),
    ),
  { functional: true },
);

export const updateCliente$ = createEffect(
  (actions$ = inject(Actions), service = inject(ClientesService)) =>
    actions$.pipe(
      ofType(ClientesActions.update),
      mergeMap(({ id, req }) =>
        service.actualizar(id, req).pipe(
          map((item) => ClientesActions.updateSuccess({ item })),
          catchError((err) => of(ClientesActions.opFailure({ error: err?.error?.error ?? 'Error al actualizar' }))),
        ),
      ),
    ),
  { functional: true },
);

export const darBajaCliente$ = createEffect(
  (actions$ = inject(Actions), service = inject(ClientesService)) =>
    actions$.pipe(
      ofType(ClientesActions.darBaja),
      mergeMap(({ id }) =>
        service.darDeBaja(id).pipe(
          map(() => ClientesActions.darBajaSuccess({ id })),
          catchError((err) => of(ClientesActions.opFailure({ error: err?.error?.error ?? 'Error al dar de baja' }))),
        ),
      ),
    ),
  { functional: true },
);

export const listaNegraCliente$ = createEffect(
  (actions$ = inject(Actions), service = inject(ClientesService)) =>
    actions$.pipe(
      ofType(ClientesActions.listaNegra),
      mergeMap(({ id, req }) =>
        service.cambiarListaNegra(id, req).pipe(
          map((item) => ClientesActions.listaNegraSuccess({ item })),
          catchError((err) => of(ClientesActions.opFailure({ error: err?.error?.error ?? 'Error en lista negra' }))),
        ),
      ),
    ),
  { functional: true },
);

// Tras cualquier mutación exitosa, recarga la lista con los filtros vigentes.
export const reloadAfterMutation$ = createEffect(
  (actions$ = inject(Actions), store = inject(Store)) =>
    actions$.pipe(
      ofType(
        ClientesActions.createSuccess,
        ClientesActions.updateSuccess,
        ClientesActions.darBajaSuccess,
        ClientesActions.listaNegraSuccess,
      ),
      withLatestFrom(store.select(clientesFeature.selectClientesState)),
      map(([, s]) => ClientesActions.load({ page: s.page, size: s.size, estado: s.estado, q: s.q })),
    ),
  { functional: true },
);
