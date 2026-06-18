import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { KeycloakService } from '../../core/auth/keycloak.service';
import { Notificacion } from '../../core/models/notificacion.model';
import { NotificacionesService } from './data/notificaciones.service';

@Component({
  selector: 'app-notificacion-detalle',
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule],
  templateUrl: './notificacion-detalle.html',
  styleUrl: './notificacion-detalle.scss',
})
export class NotificacionDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(NotificacionesService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly keycloak = inject(KeycloakService);

  protected readonly notif = signal<Notificacion | null>(null);
  private id = '';

  protected readonly puedeGestionar = computed(() =>
    ['admin', 'super_admin', 'agente_cobranzas'].some((r) => this.keycloak.hasRole(r)),
  );
  protected readonly esEnviado = computed(() => this.notif()?.estado === 'enviado');

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') ?? '';
    this.cargar();
  }

  private cargar(): void {
    if (!this.id) {
      return;
    }
    this.service.obtener(this.id).subscribe((n) => this.notif.set(n));
  }

  private onError(e: { error?: { error?: string } }): void {
    this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 });
  }

  enviar(): void {
    this.service.enviar(this.id).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }

  reintentar(): void {
    this.service.reintentar(this.id).subscribe({ next: () => this.cargar(), error: (e) => this.onError(e) });
  }
}
