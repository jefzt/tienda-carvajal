package com.carvajal.wishlist.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "registro_movimientos")
@Data
public class RegistroMovimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Long idMovimiento;

    @Column(name = "id_cliente")
    private Long idCliente;

    @Column(name = "id_producto")
    private Long idProducto;

    @Column(name = "unidades")
    private Integer unidades;

    @Column(name = "tipo_movimiento")
    private String tipoMovimiento;

    @Column(name = "nota")
    private String nota;

    @Column(name = "fecha_movimiento")
    private LocalDateTime fechaMovimiento;
}