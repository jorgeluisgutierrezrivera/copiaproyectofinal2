import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { CategoriaVehiculo } from '../../core/models/vehiculo.model';
import { VehiculosService } from './data/vehiculos.service';
import { CategoriaForm } from './categoria-form';

@Component({
  selector: 'app-categorias',
  imports: [RouterLink, MatTableModule, MatButtonModule, MatIconModule],
  templateUrl: './categorias.html',
  styleUrl: './categorias.scss',
})
export class Categorias implements OnInit {
  private readonly service = inject(VehiculosService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly categorias = signal<CategoriaVehiculo[]>([]);
  protected readonly columnas = ['nombre', 'precioDia', 'deposito', 'pasajerosMax'];

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.service.listarCategorias().subscribe((c) => this.categorias.set(c));
  }

  nueva(): void {
    const ref = this.dialog.open(CategoriaForm, { width: '500px' });
    ref.afterClosed().subscribe((req) => {
      if (req) {
        this.service.crearCategoria(req).subscribe({
          next: () => this.cargar(),
          error: (e) => this.snackBar.open(e?.error?.error ?? 'Error', 'Cerrar', { duration: 4000 }),
        });
      }
    });
  }
}
