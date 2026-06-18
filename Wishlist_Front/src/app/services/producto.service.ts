import { Injectable } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

import { ProductoCatalogo } from '../models/models';

@Injectable({

  providedIn:'root'

})

export class ProductoService{

  private url='http://localhost:8080/productos';

  constructor(

    private http:HttpClient

  ){}

  obtenerCatalogo():Observable<ProductoCatalogo[]>{

    return this.http.get<ProductoCatalogo[]>(`${this.url}/catalogo`);

  }

}