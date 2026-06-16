import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { provideStore, Store } from '@ngrx/store';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';

import { routes } from './app.routes';
import { KeycloakService } from './core/auth/keycloak.service';
import { authInterceptor } from './core/auth/auth.interceptor';
import { apiErrorInterceptor } from './core/http/api-error.interceptor';
import { authFeature } from './core/auth/state/auth.reducer';
import * as authEffects from './core/auth/state/auth.effects';
import { AuthActions } from './core/auth/state/auth.actions';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor, apiErrorInterceptor])),
    provideAnimationsAsync(),
    provideStore({}),
    provideState(authFeature),
    provideEffects(authEffects),
    provideAppInitializer(() => {
      const keycloak = inject(KeycloakService);
      const store = inject(Store);
      // Tras autenticar con Keycloak, resuelve el perfil local (ms-auth /me).
      return keycloak.init().then(() => store.dispatch(AuthActions.loadProfile()));
    }),
  ],
};
