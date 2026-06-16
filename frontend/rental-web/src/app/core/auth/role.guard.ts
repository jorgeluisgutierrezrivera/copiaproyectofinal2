import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { KeycloakService } from './keycloak.service';

/** Permite la ruta si el usuario tiene alguno de los roles indicados; si no, redirige a /inicio. */
export function rolGuard(...roles: string[]): CanActivateFn {
  return () => {
    const keycloak = inject(KeycloakService);
    const router = inject(Router);
    return roles.some((r) => keycloak.hasRole(r)) ? true : router.parseUrl('/inicio');
  };
}
