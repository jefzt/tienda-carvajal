package com.carvajal.wishlist.dto;

import lombok.Data;

@Data
public class RespuestaDTO<T> {
    private String mensaje;
    private T datos;
}