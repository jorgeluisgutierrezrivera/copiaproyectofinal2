import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Cliente, ListaNegraRequest } from '../../core/models/cliente.model';

@Component({
  selector: 'app-lista-negra-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data.listaNegra ? 'Quitar de lista negra' : 'Poner en lista negra' }}</h2>
    <mat-dialog-content>
      <p>{{ data.nombre }} {{ data.apellido }}</p>
      @if (!data.listaNegra) {
        <form [formGroup]="form">
          <mat-form-field appearance="outline" style="width: 360px; max-width: 100%;">
            <mat-label>Motivo</mat-label>
            <input matInput formControlName="motivo" />
            @if (form.controls.motivo.hasError('required')) {
              <mat-error>El motivo es requerido</mat-error>
            }
          </mat-form-field>
        </form>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="cancelar()">Cancelar</button>
      <button mat-flat-button color="primary" (click)="confirmar()">Confirmar</button>
    </mat-dialog-actions>
  `,
})
export class ListaNegraDialog {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<ListaNegraDialog>);
  protected readonly data = inject<Cliente>(MAT_DIALOG_DATA);

  protected readonly form = this.fb.nonNullable.group({
    motivo: ['', [Validators.required]],
  });

  confirmar(): void {
    if (this.data.listaNegra) {
      this.dialogRef.close({ enLista: false } as ListaNegraRequest);
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close({ enLista: true, motivo: this.form.getRawValue().motivo } as ListaNegraRequest);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
