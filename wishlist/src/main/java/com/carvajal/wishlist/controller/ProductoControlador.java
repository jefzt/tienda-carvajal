package com.carvajal.wishlist.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carvajal.wishlist.dto.ProductoCatalogoDTO;
import com.carvajal.wishlist.service.ProductoServicio;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductoControlador {

    private final ProductoServicio productoServicio;

    @GetMapping("/catalogo")
    public List<ProductoCatalogoDTO> obtenerCatalogo() {
        return productoServicio.obtenerCatalogo();
    }
}