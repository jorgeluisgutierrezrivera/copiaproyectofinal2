import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { CargoRequest } from '../../core/models/alquiler.model';

@Component({
  selector: 'app-cargo-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Agregar cargo adicional</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="col">
        <mat-form-field appearance="outline">
          <mat-label>Concepto</mat-label>
          <input matInput formControlName="concepto" />
          @if (form.controls.concepto.hasError('required')) {
            <mat-error>El concepto es requerido</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Monto</mat-label>
          <input matInput type="number" step="0.01" formControlName="monto" />
          @if (form.controls.monto.hasError('required')) {
            <mat-error>El monto es requerido</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Motivo</mat-label>
          <input matInput formControlName="motivo" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="guardar()">Agregar</button>
    </mat-dialog-actions>
  `,
  styles: [`.col { display: flex; flex-direction: column; gap: 4px; min-width: 360px; margin-top: 8px; } mat-form-field { width: 100%; }`],
})
export class CargoForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<CargoForm>);

  protected readonly form = this.fb.nonNullable.group({
    concepto: ['', [Validators.required, Validators.maxLength(120)]],
    monto: [null as number | null, [Validators.required]],
    motivo: [''],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const req: CargoRequest = {
      concepto: raw.concepto,
      monto: raw.monto as number,
      motivo: raw.motivo || undefined,
    };
    this.dialogRef.close(req);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
