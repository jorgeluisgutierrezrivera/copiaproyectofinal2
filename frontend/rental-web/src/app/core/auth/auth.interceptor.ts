import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { KeycloakService } from './keycloak.service';
import { environment } from '../../../environments/environment';

/**
 * Adjunta el JWT (Authorization: Bearer ...) a las llamadas a la API.
 * Refresca el token si está por expirar antes de enviar la petición.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // Solo a las llamadas hacia la API (vía Traefik); no a assets locales.
  if (!req.url.startsWith(environment.apiBaseUrl)) {
    return next(req);
  }
  const keycloak = inject(KeycloakService);
  return from(keycloak.updateToken()).pipe(
    switchMap((token) => {
      const authReq = token
        ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
        : req;
      return next(authReq);
    }),
  );
};
