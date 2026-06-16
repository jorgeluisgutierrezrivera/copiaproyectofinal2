import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

/**
 * Punto central de manejo de errores de la API. El backend responde con
 * { status, error, timestamp }; aquí se registra y se re-lanza para que
 * cada feature decida cómo mostrarlo al usuario.
 */
export const apiErrorInterceptor: HttpInterceptorFn = (req, next) =>
  next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const detalle = error.error?.error ?? error.message;
      console.error(`[API ${error.status}] ${detalle}`);
      return throwError(() => error);
    }),
  );
