import { Component, OnInit } from '@angular/core';
import { ProductoService } from '../../services/producto.service';
import { DeseoService } from '../../services/deseo.service';
import { ProductoCatalogo } from '../../models/models';

@Component({
  selector: 'app-catalogo',
  standalone: false,
  templateUrl: './catalog.component.html',
  styleUrls: ['./catalog.component.scss']
})
export class CatalogoComponent implements OnInit {

  readonly ID_CLIENTE = 1;

  productos: ProductoCatalogo[] = [];
  cargando = true;
  mensaje = '';

  modalAbierto = false;

  productoSeleccionado: ProductoCatalogo | null = null;

  unidades = 1;
  nota = '';

  constructor(
    private productoService: ProductoService,
    private deseoService: DeseoService
  ) { }

  ngOnInit(): void {
    this.cargarCatalogo();
  }

  cargarCatalogo(): void {

    this.cargando = true;

    this.productoService.obtenerCatalogo().subscribe({

      next: (productos) => {

        this.productos = productos;
        this.cargando = false;

      },

      error: () => {

        this.mensaje = 'Error al cargar el catálogo.';
        this.cargando = false;

      }

    });

  }

  abrirModal(producto: ProductoCatalogo): void {

    this.productoSeleccionado = producto;
    this.unidades = 1;
    this.nota = '';
    this.modalAbierto = true;

  }

  cerrarModal(): void {

    this.modalAbierto = false;
    this.productoSeleccionado = null;

  }

  agregarADeseos(): void {

    if (!this.productoSeleccionado) {
      return;
    }

    this.deseoService.agregarDeseo({

      idCliente: this.ID_CLIENTE,
      idProducto: this.productoSeleccionado.idProducto,
      unidades: this.unidades,
      nota: this.nota || 'Sin nota'

    }).subscribe({

      next: (respuesta) => {

        this.mensaje = respuesta.mensaje;
        this.cerrarModal();

      },

      error: () => {

        this.mensaje = 'Error al agregar el producto.';

      }

    });

  }

}