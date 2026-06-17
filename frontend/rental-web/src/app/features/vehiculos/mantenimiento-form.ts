import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MantenimientoRequest, TipoMantenimiento } from '../../core/models/vehiculo.model';

@Component({
  selector: 'app-mantenimiento-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  template: `
    <h2 mat-dialog-title>Registrar mantenimiento</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="col">
        <mat-form-field appearance="outline">
          <mat-label>Tipo</mat-label>
          <mat-select formControlName="tipo">
            @for (t of tipos; track t) {
              <mat-option [value]="t">{{ t }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Descripción</mat-label>
          <input matInput formControlName="descripcion" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Taller</mat-label>
          <input matInput formControlName="taller" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Fecha de entrada</mat-label>
          <input matInput type="date" formControlName="fechaEntrada" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Registrar</button>
    </mat-dialog-actions>
  `,
  styles: [`.col { display: flex; flex-direction: column; gap: 4px; min-width: 360px; margin-top: 8px; } mat-form-field { width: 100%; }`],
})
export class MantenimientoForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<MantenimientoForm>);
  protected readonly tipos: TipoMantenimiento[] = ['preventivo', 'correctivo', 'revision'];

  protected readonly form = this.fb.nonNullable.group({
    tipo: ['preventivo' as TipoMantenimiento, [Validators.required]],
    descripcion: ['', [Validators.required]],
    taller: [''],
    fechaEntrada: [new Date().toISOString().substring(0, 10), [Validators.required]],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue() as MantenimientoRequest);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
