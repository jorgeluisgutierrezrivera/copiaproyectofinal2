import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { EntregaRequest } from '../../core/models/alquiler.model';

@Component({
  selector: 'app-entrega-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Entregar vehículo</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="col">
        <mat-form-field appearance="outline">
          <mat-label>Km de salida</mat-label>
          <input matInput type="number" formControlName="kmSalida" />
          @if (form.controls.kmSalida.hasError('required')) {
            <mat-error>El km de salida es requerido</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Combustible salida (0–1)</mat-label>
          <input matInput type="number" step="0.1" formControlName="combustibleSalida" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Lugar de entrega</mat-label>
          <input matInput formControlName="lugarEntrega" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Entregar</button>
    </mat-dialog-actions>
  `,
  styles: [`.col { display: flex; flex-direction: column; gap: 4px; min-width: 360px; margin-top: 8px; } mat-form-field { width: 100%; }`],
})
export class EntregaForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<EntregaForm>);
  private readonly km = inject<{ kmActual?: number }>(MAT_DIALOG_DATA, { optional: true });

  protected readonly form = this.fb.nonNullable.group({
    kmSalida: [this.km?.kmActual ?? 0, [Validators.required, Validators.min(0)]],
    combustibleSalida: [null as number | null],
    lugarEntrega: [''],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: EntregaRequest = {
      kmSalida: raw.kmSalida,
      combustibleSalida: raw.combustibleSalida ?? undefined,
      lugarEntrega: raw.lugarEntrega || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
