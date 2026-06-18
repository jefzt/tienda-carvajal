package com.carvajal.wishlist.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carvajal.wishlist.entity.Cliente;


public interface ClienteRepositorio extends JpaRepository<Cliente, Long> {
}