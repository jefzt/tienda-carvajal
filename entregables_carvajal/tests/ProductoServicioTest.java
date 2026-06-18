package com.carvajal.wishlist.service;

import com.carvajal.wishlist.dto.ProductoCatalogoDTO;
import com.carvajal.wishlist.entity.Producto;
import com.carvajal.wishlist.repository.ProductoRepositorio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del ProductoServicio.
 * Valida el mapeo correcto a DTO y el calculo del campo "disponible".
 */
@ExtendWith(MockitoExtension.class)
class ProductoServicioTest {

    @Mock
    private ProductoRepositorio productoRepositorio;

    @InjectMocks
    private ProductoServicio productoServicio;

    @Test
    @DisplayName("Obtener catalogo retorna todos los productos con campo disponible calculado")
    void obtenerCatalogo_conProductos_retornaListaMapeadaConDisponibilidadCorrecta() {
        Producto conStock = new Producto();
        conStock.setIdProducto(1L);
        conStock.setNombre("Smartphone");
        conStock.setDescripcion("desc");
        conStock.setPrecio(new BigDecimal("1000"));
        conStock.setCantidadDisponible(10);
        conStock.setMarca("Samsung");
        conStock.setCategoria("Tecnologia");

        Producto sinStock = new Producto();
        sinStock.setIdProducto(2L);
        sinStock.setNombre("Camara Web");
        sinStock.setDescripcion("desc");
        sinStock.setPrecio(new BigDecimal("220000"));
        sinStock.setCantidadDisponible(0);
        sinStock.setMarca("Logitech");
        sinStock.setCategoria("Accesorios");

        when(productoRepositorio.findAll()).thenReturn(Arrays.asList(conStock, sinStock));

        List<ProductoCatalogoDTO> resultado = productoServicio.obtenerCatalogo();

        assertThat(resultado).hasSize(2);

        ProductoCatalogoDTO primero = resultado.get(0);
        assertThat(primero.getNombre()).isEqualTo("Smartphone");
        assertThat(primero.getDisponible()).isTrue();

        ProductoCatalogoDTO segundo = resultado.get(1);
        assertThat(segundo.getNombre()).isEqualTo("Camara Web");
        assertThat(segundo.getDisponible()).isFalse();
    }

    @Test
    @DisplayName("Obtener catalogo cuando no hay productos retorna lista vacia")
    void obtenerCatalogo_sinProductos_retornaListaVacia() {
        when(productoRepositorio.findAll()).thenReturn(Collections.emptyList());

        List<ProductoCatalogoDTO> resultado = productoServicio.obtenerCatalogo();

        assertThat(resultado).isEmpty();
    }
}
