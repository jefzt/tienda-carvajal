export interface ProductoCatalogo {

  idProducto: number;
  nombre: string;
  descripcion: string;
  precio: number;
  cantidadDisponible: number;
  marca: string;
  categoria: string;
  disponible: boolean;

}

export interface DeseoDetalle {

  idDeseo: number;
  idProducto: number;
  nombreProducto: string;
  descripcion: string;
  marca: string;
  precio: number;
  cantidadDisponible: number;
  unidades: number;
  fechaAgregado: string;
  nota: string;
  sinDisponibilidad: boolean;
  alertaDisponibilidad: string;

}

export interface Movimiento {

  idMovimiento: number;
  idProducto: number;
  nombreProducto: string;
  marca: string;
  unidades: number;
  tipoMovimiento: string;
  nota: string;
  fechaMovimiento: string;

}

export interface RespuestaDTO<T>{

  mensaje:string;
  datos:T;

}

export interface RespuestaGeneralDTO{

  mensaje:string;

}

export interface AgregarProductoDeseoDTO{

  idCliente:number;
  idProducto:number;
  unidades:number;
  nota:string;

}

export interface ModificarUnidadesDTO{

  unidades:number;
  nota:string;

}