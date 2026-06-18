package com.carvajal.wishlist.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ProductoCatalogoDTO {
    private Long idProducto;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer cantidadDisponible;
    private String marca;
    private String categoria;
    private Boolean disponible;
}