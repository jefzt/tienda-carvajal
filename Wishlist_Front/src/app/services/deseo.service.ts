import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AgregarProductoDeseoDTO,
  DeseoDetalle,
  ModificarUnidadesDTO,
  Movimiento,
  RespuestaDTO,
  RespuestaGeneralDTO
} from '../models/models';

@Injectable({ providedIn: 'root' })
export class DeseoService {

  private baseUrl = 'http://localhost:8080/deseos';

  constructor(private http: HttpClient) {}

  obtenerDeseos(idCliente: number): Observable<RespuestaDTO<DeseoDetalle[]>> {
    return this.http.get<RespuestaDTO<DeseoDetalle[]>>(`${this.baseUrl}/${idCliente}`);
  }

  agregarDeseo(body: AgregarProductoDeseoDTO): Observable<RespuestaGeneralDTO> {
    return this.http.post<RespuestaGeneralDTO>(`${this.baseUrl}/agregar`, body);
  }

  modificarDeseo(idDeseo: number, body: ModificarUnidadesDTO): Observable<RespuestaGeneralDTO> {
    return this.http.put<RespuestaGeneralDTO>(`${this.baseUrl}/actualizar/${idDeseo}`, body);
  }

  eliminarDeseo(idDeseo: number): Observable<RespuestaGeneralDTO> {
    return this.http.delete<RespuestaGeneralDTO>(`${this.baseUrl}/eliminar/${idDeseo}`);
  }

  obtenerMovimientos(idCliente: number): Observable<RespuestaDTO<Movimiento[]>> {
    return this.http.get<RespuestaDTO<Movimiento[]>>(`${this.baseUrl}/movimientos/${idCliente}`);
  }
}
