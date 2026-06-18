import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Store } from '@ngrx/store';
import { KeycloakService } from './core/auth/keycloak.service';
import { authFeature } from './core/auth/state/auth.reducer';

@Component({
  selector: 'app-root',
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private readonly keycloak = inject(KeycloakService);
  private readonly store = inject(Store);

  protected readonly title = 'rental-system';
  protected readonly usuario = this.store.selectSignal(authFeature.selectUsuario);
  protected readonly esAdmin =
    this.keycloak.hasRole('admin') || this.keycloak.hasRole('super_admin');
  protected readonly puedeNotif = ['admin', 'super_admin', 'supervisor', 'agente_cobranzas'].some((r) =>
    this.keycloak.hasRole(r),
  );
  protected readonly puedeAuditoria = ['admin', 'super_admin', 'supervisor'].some((r) =>
    this.keycloak.hasRole(r),
  );
  protected readonly puedeReportes = ['admin', 'super_admin', 'supervisor'].some((r) =>
    this.keycloak.hasRole(r),
  );

  protected readonly displayName = computed(() => {
    const u = this.usuario();
    return u ? `${u.nombre} ${u.apellido}` : this.keycloak.username;
  });
  protected readonly rolNombre = computed(() => this.usuario()?.rol?.nombre ?? '');

  logout(): void {
    void this.keycloak.logout();
  }
}
