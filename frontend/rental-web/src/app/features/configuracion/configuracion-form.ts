import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Configuracion, ConfiguracionUpdate } from '../../core/models/configuracion.model';

@Component({
  selector: 'app-configuracion-form',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
  ],
  templateUrl: './configuracion-form.html',
  styleUrl: './configuracion-form.scss',
})
export class ConfiguracionForm {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<ConfiguracionForm>);
  protected readonly data = inject<Configuracion>(MAT_DIALOG_DATA);

  protected readonly form = this.fb.nonNullable.group({
    valor: [this.data.valor, [Validators.required]],
    descripcion: [this.data.descripcion ?? '', [Validators.maxLength(255)]],
  });

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const cambios: ConfiguracionUpdate = this.form.getRawValue();
    this.dialogRef.close(cambios);
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
