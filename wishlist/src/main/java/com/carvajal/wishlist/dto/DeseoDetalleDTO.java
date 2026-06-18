package com.carvajal.wishlist.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DeseoDetalleDTO {
    private Long idDeseo;
    private Long idProducto;
    private String nombreProducto;
    private String descripcion;
    private String marca;
    private BigDecimal precio;
    private Integer cantidadDisponible;
    private Integer unidades;
    private LocalDateTime fechaAgregado;
    private String nota;
    private Boolean sinDisponibilidad;
    private String alertaDisponibilidad;
}