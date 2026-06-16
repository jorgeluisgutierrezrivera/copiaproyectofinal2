import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { environment } from '../../../environments/environment';

/**
 * Envoltura sobre keycloak-js. Centraliza la sesión OIDC del usuario:
 * inicialización, token, datos del usuario y roles del realm.
 * Los tokens viven en memoria (no en localStorage).
 */
@Injectable({ providedIn: 'root' })
export class KeycloakService {
  private readonly keycloak = new Keycloak({
    url: environment.keycloak.url,
    realm: environment.keycloak.realm,
    clientId: environment.keycloak.clientId,
  });

  /** Se invoca una vez al arrancar la app (provideAppInitializer). */
  async init(): Promise<boolean> {
    const authenticated = await this.keycloak.init({
      onLoad: 'login-required', // app interna: todos deben autenticarse
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
    this.keycloak.onTokenExpired = () => {
      void this.keycloak.updateToken(30);
    };
    return authenticated;
  }

  get authenticated(): boolean {
    return !!this.keycloak.authenticated;
  }

  get token(): string | undefined {
    return this.keycloak.token;
  }

  get username(): string {
    const t = this.keycloak.tokenParsed as Record<string, unknown> | undefined;
    return (t?.['preferred_username'] as string) ?? (t?.['email'] as string) ?? '';
  }

  get fullName(): string {
    const t = this.keycloak.tokenParsed as Record<string, unknown> | undefined;
    const name = [t?.['given_name'], t?.['family_name']].filter(Boolean).join(' ');
    return name || this.username;
  }

  /** Roles de realm (realm_access.roles) — lo que valida @RolesAllowed en el backend. */
  get roles(): string[] {
    return this.keycloak.tokenParsed?.realm_access?.roles ?? [];
  }

  hasRole(role: string): boolean {
    return this.roles.includes(role);
  }

  login(): Promise<void> {
    return this.keycloak.login();
  }

  logout(): Promise<void> {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }

  /** Refresca el token si está por expirar; devuelve el token vigente. */
  async updateToken(minValiditySeconds = 30): Promise<string | undefined> {
    try {
      await this.keycloak.updateToken(minValiditySeconds);
    } catch {
      await this.login();
    }
    return this.keycloak.token;
  }
}
