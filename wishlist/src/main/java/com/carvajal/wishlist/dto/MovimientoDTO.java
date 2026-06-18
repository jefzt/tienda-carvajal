package com.carvajal.wishlist.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class MovimientoDTO {
    private Long idMovimiento;
    private Long idProducto;
    private String nombreProducto;
    private String marca;
    private Integer unidades;
    private String tipoMovimiento;
    private String nota;
    private LocalDateTime fechaMovimiento;
}