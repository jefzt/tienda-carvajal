package com.carvajal.wishlist.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.carvajal.wishlist.dto.ProductoCatalogoDTO;
import com.carvajal.wishlist.entity.Producto;
import com.carvajal.wishlist.repository.ProductoRepositorio;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoServicio {

    private final ProductoRepositorio productoRepositorio;

    public List<ProductoCatalogoDTO> obtenerCatalogo() {
        List<ProductoCatalogoDTO> lista = new ArrayList<>();
        List<Producto> productos = productoRepositorio.findAll();

        for (Producto producto : productos) {
            ProductoCatalogoDTO dto = new ProductoCatalogoDTO();
            dto.setIdProducto(producto.getIdProducto());
            dto.setNombre(producto.getNombre());
            dto.setDescripcion(producto.getDescripcion());
            dto.setPrecio(producto.getPrecio());
            dto.setCantidadDisponible(producto.getCantidadDisponible());
            dto.setMarca(producto.getMarca());
            dto.setCategoria(producto.getCategoria());
            dto.setDisponible(producto.getCantidadDisponible() != null
                    && producto.getCantidadDisponible() > 0);
            lista.add(dto);
        }

        return lista;
    }
}