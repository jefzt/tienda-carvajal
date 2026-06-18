package com.carvajal.wishlist.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carvajal.wishlist.entity.DeseoProducto;


public interface DeseoProductoRepositorio extends JpaRepository<DeseoProducto, Long> {

    List<DeseoProducto> findByIdCliente(Long idCliente);

    Optional<DeseoProducto> findByIdClienteAndIdProducto(Long idCliente, Long idProducto);
}