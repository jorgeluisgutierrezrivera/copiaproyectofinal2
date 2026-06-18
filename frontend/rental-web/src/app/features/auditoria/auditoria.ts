import { SlicePipe } from '@angular/common';
import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { Store } from '@ngrx/store';
import { AuditoriaActions } from './state/auditoria.actions';
import { auditoriaFeature } from './state/auditoria.reducer';

@Component({
  selector: 'app-auditoria',
  imports: [
    FormsModule,
    RouterLink,
    SlicePipe,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  templateUrl: './auditoria.html',
  styleUrl: './auditoria.scss',
})
export class Auditoria implements OnInit {
  private readonly store = inject(Store);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly items = this.store.selectSignal(auditoriaFeature.selectItems);
  protected readonly loading = this.store.selectSignal(auditoriaFeature.selectLoading);
  private readonly error = this.store.selectSignal(auditoriaFeature.selectError);

  protected readonly tabla = signal<string>('');
  protected readonly accion = signal<string>('');
  protected readonly columnas = ['fecha', 'usuario', 'tabla', 'registro', 'accion', 'acciones'];

  constructor() {
    effect(() => {
      const err = this.error();
      if (err) {
        this.snackBar.open(err, 'Cerrar', { duration: 4000 });
      }
    });
  }

  ngOnInit(): void {
    this.buscar();
  }

  buscar(): void {
    this.store.dispatch(
      AuditoriaActions.load({ page: 0, size: 20, tabla: this.tabla() || undefined, accion: this.accion() || undefined }),
    );
  }
}
