import { JsonPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Auditoria } from '../../core/models/auditoria.model';
import { AuditoriaService } from './data/auditoria.service';

@Component({
  selector: 'app-auditoria-detalle',
  imports: [RouterLink, JsonPipe, MatCardModule, MatButtonModule, MatIconModule],
  templateUrl: './auditoria-detalle.html',
  styleUrl: './auditoria-detalle.scss',
})
export class AuditoriaDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(AuditoriaService);

  protected readonly entry = signal<Auditoria | null>(null);

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    if (id) {
      this.service.obtener(id).subscribe((a) => this.entry.set(a));
    }
  }
}
