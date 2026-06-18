package com.carvajal.wishlist.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carvajal.wishlist.entity.RegistroMovimiento;


public interface RegistroMovimientoRepositorio extends JpaRepository<RegistroMovimiento, Long> {

    List<RegistroMovimiento> findByIdClienteOrderByFechaMovimientoDesc(Long idCliente);
}