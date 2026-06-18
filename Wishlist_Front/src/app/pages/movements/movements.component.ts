import { Component, OnInit } from '@angular/core';
import { DeseoService } from '../../services/deseo.service';
import { Movimiento } from '../../models/models';

@Component({
  selector: 'app-movimientos',
  standalone: false,
  templateUrl: './movements.component.html',
  styleUrls: ['./movements.component.scss']
})
export class MovimientosComponent implements OnInit {

  readonly ID_CLIENTE = 1;

  movimientos: Movimiento[] = [];

  cargando = true;

  constructor(
    private deseoService: DeseoService
  ) { }

  ngOnInit(): void {
    this.cargarMovimientos();
  }

  cargarMovimientos(): void {

    this.deseoService.obtenerMovimientos(this.ID_CLIENTE).subscribe({

      next: (respuesta) => {

        this.movimientos = respuesta.datos;

        this.cargando = false;

      },

      error: () => {

        this.cargando = false;

      }

    });

  }

  obtenerClase(tipo: string): string {

    switch (tipo) {

      case 'AGREGADO':
        return 'badge--success';

      case 'ELIMINADO':
        return 'badge--danger';

      default:
        return 'badge--warning';

    }

  }

}