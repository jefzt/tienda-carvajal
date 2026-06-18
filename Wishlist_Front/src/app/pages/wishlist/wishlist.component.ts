import { Component, OnInit } from '@angular/core';
import { DeseoService } from '../../services/deseo.service';
import { DeseoDetalle } from '../../models/models';

@Component({
  selector: 'app-deseos',
  standalone: false,
  templateUrl: './wishlist.component.html',
  styleUrls: ['./wishlist.component.scss']
})
export class DeseosComponent implements OnInit {

  readonly ID_CLIENTE = 1;

  deseos: DeseoDetalle[] = [];

  cargando = true;

  mensaje = '';

  modalEditar = false;

  deseoSeleccionado: DeseoDetalle | null = null;

  unidadesEditar = 1;

  notaEditar = '';

  constructor(
    private deseoService: DeseoService
  ) {}

  ngOnInit(): void {
    this.cargarDeseos();
  }

  cargarDeseos(): void {

    this.cargando = true;

    this.deseoService.obtenerDeseos(this.ID_CLIENTE).subscribe({

      next: (respuesta) => {

        this.deseos = respuesta.datos;

        this.cargando = false;

      },

      error: () => {

        this.mensaje = 'Error al cargar la lista de deseos.';

        this.cargando = false;

      }

    });

  }

  eliminar(idDeseo: number): void {

    this.deseoService.eliminarDeseo(idDeseo).subscribe({

      next: (respuesta) => {

        this.mensaje = respuesta.mensaje;

        this.cargarDeseos();

        setTimeout(() => {

          this.mensaje = '';

        }, 3000);

      }

    });

  }

  abrirEditar(deseo: DeseoDetalle): void {

    this.deseoSeleccionado = deseo;

    this.unidadesEditar = deseo.unidades;

    this.notaEditar = deseo.nota;

    this.modalEditar = true;

  }

  cerrarEditar(): void {

    this.modalEditar = false;

    this.deseoSeleccionado = null;

  }

  guardarEdicion(): void {

    if (!this.deseoSeleccionado) {

      return;

    }

    this.deseoService.modificarDeseo(

      this.deseoSeleccionado.idDeseo,

      {

        unidades: this.unidadesEditar,

        nota: this.notaEditar

      }

    ).subscribe({

      next: (respuesta) => {

        this.mensaje = respuesta.mensaje;

        this.cerrarEditar();

        this.cargarDeseos();

        setTimeout(() => {

          this.mensaje = '';

        }, 3000);

      }

    });

  }

}