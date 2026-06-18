import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Cliente } from '../../core/models/cliente.model';
import { CanalNotif, NotificacionRequest } from '../../core/models/notificacion.model';
import { ClientesService } from '../clientes/data/clientes.service';

@Component({
  selector: 'app-notificacion-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  template: `
    <h2 mat-dialog-title>Registrar notificación</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="col">
        <mat-form-field appearance="outline">
          <mat-label>Cliente</mat-label>
          <mat-select formControlName="clienteId">
            @for (c of clientes(); track c.id) {
              <mat-option [value]="c.id">{{ c.nombre }} {{ c.apellido }} — {{ c.nroDocumento }}</mat-option>
            }
          </mat-select>
          @if (form.controls.clienteId.hasError('required')) {
            <mat-error>El cliente es requerido</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Canal</mat-label>
          <mat-select formControlName="canal">
            <mat-option value="email">Email</mat-option>
            <mat-option value="sms">SMS</mat-option>
            <mat-option value="in_app">In-app</mat-option>
            <mat-option value="whatsapp">WhatsApp</mat-option>
          </mat-select>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Asunto</mat-label>
          <input matInput formControlName="asunto" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Mensaje</mat-label>
          <textarea matInput rows="3" formControlName="mensaje"></textarea>
          @if (form.controls.mensaje.hasError('required')) {
            <mat-error>El mensaje es requerido</mat-error>
          }
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Registrar</button>
    </mat-dialog-actions>
  `,
  styles: [`.col { display: flex; flex-direction: column; gap: 4px; min-width: 420px; margin-top: 8px; } mat-form-field { width: 100%; }`],
})
export class NotificacionForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<NotificacionForm>);
  private readonly clientesService = inject(ClientesService);

  protected readonly clientes = signal<Cliente[]>([]);

  protected readonly form = this.fb.nonNullable.group({
    clienteId: ['', [Validators.required]],
    canal: ['email' as CanalNotif, [Validators.required]],
    asunto: [''],
    mensaje: ['', [Validators.required]],
  });

  ngOnInit(): void {
    this.clientesService.listar(0, 200).subscribe((res) => this.clientes.set(res.content));
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: NotificacionRequest = {
      clienteId: raw.clienteId,
      canal: raw.canal,
      asunto: raw.asunto || undefined,
      mensaje: raw.mensaje,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
