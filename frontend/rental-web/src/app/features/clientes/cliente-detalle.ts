import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import {
  ClienteDetalle as ClienteDetalleModel,
  DocumentoCliente,
  HistorialEstado,
} from '../../core/models/cliente.model';
import { ClientesService } from './data/clientes.service';

@Component({
  selector: 'app-cliente-detalle',
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule, MatListModule],
  templateUrl: './cliente-detalle.html',
  styleUrl: './cliente-detalle.scss',
})
export class ClienteDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(ClientesService);

  protected readonly cliente = signal<ClienteDetalleModel | null>(null);
  protected readonly documentos = signal<DocumentoCliente[]>([]);
  protected readonly historial = signal<HistorialEstado[]>([]);

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      return;
    }
    this.service.obtener(id).subscribe((c) => this.cliente.set(c));
    this.service.listarDocumentos(id).subscribe((d) => this.documentos.set(d));
    this.service.listarHistorial(id).subscribe((h) => this.historial.set(h));
  }
}
