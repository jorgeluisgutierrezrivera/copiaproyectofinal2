import { inject } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { catchError, map, of, switchMap } from 'rxjs';
import { AuditoriaService } from '../data/auditoria.service';
import { AuditoriaActions } from './auditoria.actions';

export const loadAuditoria$ = createEffect(
  (actions$ = inject(Actions), service = inject(AuditoriaService)) =>
    actions$.pipe(
      ofType(AuditoriaActions.load),
      switchMap(({ page, size, tabla, accion }) =>
        service.listar(page, size, tabla, accion).pipe(
          map((res) => AuditoriaActions.loadSuccess({ items: res.content, total: res.totalElements })),
          catchError((err) => of(AuditoriaActions.loadFailure({ error: err?.error?.error ?? 'Error al cargar' }))),
        ),
      ),
    ),
  { functional: true },
);
