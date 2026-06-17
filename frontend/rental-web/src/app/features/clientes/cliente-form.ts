import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ClienteDetalle, ClienteRequest, TipoDocumento } from '../../core/models/cliente.model';

export interface ClienteFormData {
  cliente?: ClienteDetalle;
}

@Component({
  selector: 'app-cliente-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  templateUrl: './cliente-form.html',
  styleUrl: './cliente-form.scss',
})
export class ClienteForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<ClienteForm>);
  protected readonly data = inject<ClienteFormData>(MAT_DIALOG_DATA);
  protected readonly esEdicion = !!this.data?.cliente;
  protected readonly tipos: TipoDocumento[] = ['ci', 'pasaporte', 'ruc', 'otro'];

  private readonly c = this.data?.cliente;
  protected readonly form = this.fb.nonNullable.group({
    nombre: [this.c?.nombre ?? '', [Validators.required, Validators.maxLength(100)]],
    apellido: [this.c?.apellido ?? '', [Validators.required, Validators.maxLength(100)]],
    nroDocumento: [this.c?.nroDocumento ?? '', [Validators.required, Validators.maxLength(30)]],
    tipoDocumento: [this.c?.tipoDocumento ?? ('ci' as TipoDocumento), [Validators.required]],
    email: [this.c?.email ?? '', [Validators.email]],
    telefono: [this.c?.telefono ?? ''],
    celular: [this.c?.celular ?? ''],
    ciudad: [this.c?.ciudad ?? ''],
    departamento: [this.c?.departamento ?? ''],
    direccion: [this.c?.direccion ?? ''],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue() as ClienteRequest);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
