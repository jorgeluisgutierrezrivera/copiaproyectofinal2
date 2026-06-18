import { Component, OnInit, computed, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { Store } from '@ngrx/store';
import { KeycloakService } from '../../core/auth/keycloak.service';
import { Cliente } from '../../core/models/cliente.model';
import { ClientesService } from '../clientes/data/clientes.service';
import { NotificacionForm } from './notificacion-form';
import { NotificacionesActions } from './state/notificaciones.actions';
import { notificacionesFeature } from './state/notificaciones.reducer';

@Component({
  selector: 'app-notificaciones',
  imports: [
    FormsModule,
    RouterLink,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatFormFieldModule,
    MatSelectModule,
  ],
  templateUrl: './notificaciones.html',
  styleUrl: './notificaciones.scss',
})
export class Notificaciones implements OnInit {
  private readonly store = inject(Store);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly clientesService = inject(ClientesService);
  private readonly keycloak = inject(KeycloakService);

  protected readonly items = this.store.selectSignal(notificacionesFeature.selectItems);
  protected readonly loading = this.store.selectSignal(notificacionesFeature.selectLoading);
  private readonly error = this.store.selectSignal(notificacionesFeature.selectError);

  protected readonly clientes = signal<Map<string, Cliente>>(new Map());
  protected readonly estado = signal<string>('');
  protected readonly canal = signal<string>('');
  protected readonly columnas = ['cliente', 'canal', 'asunto', 'estado', 'intentos', 'acciones'];

  protected readonly puedeGestionar = computed(() =>
    ['admin', 'super_admin', 'agente_cobranzas'].some((r) => this.keycloak.hasRole(r)),
  );

  constructor() {
    effect(() => {
      const err = this.error();
      if (err) {
        this.snackBar.open(err, 'Cerrar', { duration: 4000 });
      }
    });
  }

  ngOnInit(): void {
    this.clientesService
      .listar(0, 200)
      .subscribe((res) => this.clientes.set(new Map(res.content.map((c) => [c.id, c]))));
    this.buscar();
  }

  buscar(): void {
    this.store.dispatch(
      NotificacionesActions.load({
        page: 0,
        size: 20,
        estado: this.estado() || undefined,
        canal: this.canal() || undefined,
      }),
    );
  }

  nombreCliente(id: string): string {
    const c = this.clientes().get(id);
    return c ? `${c.nombre} ${c.apellido}` : id.slice(0, 8);
  }

  nuevo(): void {
    const ref = this.dialog.open(NotificacionForm, { width: '480px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.store.dispatch(NotificacionesActions.create({ req }));
      }
    });
  }
}
