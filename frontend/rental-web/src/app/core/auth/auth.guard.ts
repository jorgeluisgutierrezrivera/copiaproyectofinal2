import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { KeycloakService } from './keycloak.service';

/**
 * Protege rutas que requieren sesión. Si no hay sesión, redirige al login
 * de Keycloak. (Con onLoad: 'login-required' rara vez se dispara, pero deja
 * la barrera explícita para rutas/roles futuros.)
 */
export const authGuard: CanActivateFn = async () => {
  const keycloak = inject(KeycloakService);
  if (keycloak.authenticated) {
    return true;
  }
  await keycloak.login();
  return false;
};
