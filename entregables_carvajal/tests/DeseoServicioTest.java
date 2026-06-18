package com.carvajal.wishlist.service;

import com.carvajal.wishlist.dto.AgregarProductoDeseoDTO;
import com.carvajal.wishlist.dto.DeseoDetalleDTO;
import com.carvajal.wishlist.dto.ModificarUnidadesDTO;
import com.carvajal.wishlist.dto.RespuestaDTO;
import com.carvajal.wishlist.dto.RespuestaGeneralDTO;
import com.carvajal.wishlist.entity.DeseoProducto;
import com.carvajal.wishlist.entity.Producto;
import com.carvajal.wishlist.entity.RegistroMovimiento;
import com.carvajal.wishlist.repository.DeseoProductoRepositorio;
import com.carvajal.wishlist.repository.ProductoRepositorio;
import com.carvajal.wishlist.repository.RegistroMovimientoRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del DeseoServicio.
 * Se usa Mockito para simular los repositorios y aislar la logica de negocio.
 */
@ExtendWith(MockitoExtension.class)
class DeseoServicioTest {

    @Mock
    private DeseoProductoRepositorio deseoProductoRepositorio;

    @Mock
    private ProductoRepositorio productoRepositorio;

    @Mock
    private RegistroMovimientoRepositorio registroMovimientoRepositorio;

    @InjectMocks
    private DeseoServicio deseoServicio;

    private Producto productoConStock;
    private Producto productoSinStock;
    private DeseoProducto deseoExistente;

    @BeforeEach
    void setUp() {
        productoConStock = new Producto();
        productoConStock.setIdProducto(1L);
        productoConStock.setNombre("Smartphone Galaxy A55");
        productoConStock.setDescripcion("Pantalla AMOLED 128GB");
        productoConStock.setPrecio(new BigDecimal("1299000"));
        productoConStock.setCantidadDisponible(15);
        productoConStock.setMarca("Samsung");
        productoConStock.setCategoria("Tecnologia");
        productoConStock.setActivo(true);

        productoSinStock = new Producto();
        productoSinStock.setIdProducto(2L);
        productoSinStock.setNombre("Camara Web HD");
        productoSinStock.setCantidadDisponible(0);
        productoSinStock.setPrecio(new BigDecimal("220000"));
        productoSinStock.setMarca("Logitech");

        deseoExistente = new DeseoProducto();
        deseoExistente.setIdDeseo(100L);
        deseoExistente.setIdCliente(1L);
        deseoExistente.setIdProducto(1L);
        deseoExistente.setUnidades(2);
        deseoExistente.setFechaAgregado(LocalDateTime.now());
        deseoExistente.setNota("Para regalo");
    }

    @Test
    @DisplayName("Agregar un producto valido a la lista de deseos")
    void agregar_productoValido_retornaMensajeExitoso() {
        AgregarProductoDeseoDTO solicitud = new AgregarProductoDeseoDTO();
        solicitud.setIdCliente(1L);
        solicitud.setIdProducto(1L);
        solicitud.setUnidades(2);
        solicitud.setNota("Para regalo");

        when(productoRepositorio.findById(1L)).thenReturn(Optional.of(productoConStock));
        when(deseoProductoRepositorio.findByIdClienteAndIdProducto(1L, 1L))
                .thenReturn(Optional.empty());

        RespuestaGeneralDTO respuesta = deseoServicio.agregar(solicitud);

        assertThat(respuesta.getMensaje()).contains("exitosamente");
        verify(deseoProductoRepositorio, times(1)).save(any(DeseoProducto.class));
        verify(registroMovimientoRepositorio, times(1)).save(any(RegistroMovimiento.class));
    }

    @Test
    @DisplayName("No permite agregar un producto duplicado a la lista de deseos")
    void agregar_productoDuplicado_retornaMensajeDeError() {
        AgregarProductoDeseoDTO solicitud = new AgregarProductoDeseoDTO();
        solicitud.setIdCliente(1L);
        solicitud.setIdProducto(1L);
        solicitud.setUnidades(2);
        solicitud.setNota("Para regalo");

        when(productoRepositorio.findById(1L)).thenReturn(Optional.of(productoConStock));
        when(deseoProductoRepositorio.findByIdClienteAndIdProducto(1L, 1L))
                .thenReturn(Optional.of(deseoExistente));

        RespuestaGeneralDTO respuesta = deseoServicio.agregar(solicitud);

        assertThat(respuesta.getMensaje()).contains("ya está");
        verify(deseoProductoRepositorio, never()).save(any());
        verify(registroMovimientoRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("No permite agregar un producto que no existe en el catalogo")
    void agregar_productoInexistente_retornaMensajeDeError() {
        AgregarProductoDeseoDTO solicitud = new AgregarProductoDeseoDTO();
        solicitud.setIdCliente(1L);
        solicitud.setIdProducto(999L);
        solicitud.setUnidades(1);
        solicitud.setNota("test");

        when(productoRepositorio.findById(999L)).thenReturn(Optional.empty());

        RespuestaGeneralDTO respuesta = deseoServicio.agregar(solicitud);

        assertThat(respuesta.getMensaje()).contains("no encontrado");
        verify(deseoProductoRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("Lista los deseos y marca alerta cuando el producto esta sin stock")
    void obtenerLista_productoSinStock_generaAlertaDeAgotado() {
        DeseoProducto deseoSinStock = new DeseoProducto();
        deseoSinStock.setIdDeseo(200L);
        deseoSinStock.setIdCliente(1L);
        deseoSinStock.setIdProducto(2L);
        deseoSinStock.setUnidades(1);
        deseoSinStock.setFechaAgregado(LocalDateTime.now());
        deseoSinStock.setNota("Lo quiero");

        when(deseoProductoRepositorio.findByIdCliente(1L))
                .thenReturn(Arrays.asList(deseoSinStock));
        when(productoRepositorio.findById(2L))
                .thenReturn(Optional.of(productoSinStock));

        RespuestaDTO<List<DeseoDetalleDTO>> respuesta = deseoServicio.obtenerLista(1L);

        assertThat(respuesta.getDatos()).hasSize(1);
        DeseoDetalleDTO detalle = respuesta.getDatos().get(0);
        assertThat(detalle.getSinDisponibilidad()).isTrue();
        assertThat(detalle.getAlertaDisponibilidad()).contains("agotado");
    }

    @Test
    @DisplayName("Lista los deseos y marca alerta cuando las unidades superan el stock")
    void obtenerLista_unidadesSuperanStock_generaAlertaDeStockInsuficiente() {
        DeseoProducto deseoExcesivo = new DeseoProducto();
        deseoExcesivo.setIdDeseo(300L);
        deseoExcesivo.setIdCliente(1L);
        deseoExcesivo.setIdProducto(1L);
        deseoExcesivo.setUnidades(100); // mas que el stock (15)
        deseoExcesivo.setFechaAgregado(LocalDateTime.now());

        when(deseoProductoRepositorio.findByIdCliente(1L))
                .thenReturn(Arrays.asList(deseoExcesivo));
        when(productoRepositorio.findById(1L))
                .thenReturn(Optional.of(productoConStock));

        RespuestaDTO<List<DeseoDetalleDTO>> respuesta = deseoServicio.obtenerLista(1L);

        DeseoDetalleDTO detalle = respuesta.getDatos().get(0);
        assertThat(detalle.getSinDisponibilidad()).isTrue();
        assertThat(detalle.getAlertaDisponibilidad()).contains("Solo hay");
    }

    @Test
    @DisplayName("Lista vacia retorna mensaje informativo")
    void obtenerLista_listaVacia_retornaMensajeInformativo() {
        when(deseoProductoRepositorio.findByIdCliente(1L))
                .thenReturn(Arrays.asList());

        RespuestaDTO<List<DeseoDetalleDTO>> respuesta = deseoServicio.obtenerLista(1L);

        assertThat(respuesta.getDatos()).isEmpty();
        assertThat(respuesta.getMensaje()).contains("vacía");
    }

    @Test
    @DisplayName("Actualizar un deseo existente guarda los nuevos valores y registra movimiento")
    void actualizar_deseoExistente_actualizaYRegistraMovimiento() {
        ModificarUnidadesDTO solicitud = new ModificarUnidadesDTO();
        solicitud.setUnidades(5);
        solicitud.setNota("Cambio de cantidad");

        when(deseoProductoRepositorio.findById(100L))
                .thenReturn(Optional.of(deseoExistente));

        RespuestaGeneralDTO respuesta = deseoServicio.actualizar(100L, solicitud);

        assertThat(respuesta.getMensaje()).contains("actualizado exitosamente");
        verify(deseoProductoRepositorio, times(1)).save(any(DeseoProducto.class));
        verify(registroMovimientoRepositorio, times(1)).save(any(RegistroMovimiento.class));
    }

    @Test
    @DisplayName("Eliminar un deseo existente lo borra y registra movimiento")
    void eliminar_deseoExistente_eliminaYRegistraMovimiento() {
        when(deseoProductoRepositorio.findById(100L))
                .thenReturn(Optional.of(deseoExistente));

        RespuestaGeneralDTO respuesta = deseoServicio.eliminar(100L);

        assertThat(respuesta.getMensaje()).contains("eliminado exitosamente");
        verify(deseoProductoRepositorio, times(1)).deleteById(100L);
        verify(registroMovimientoRepositorio, times(1)).save(any(RegistroMovimiento.class));
    }

    @Test
    @DisplayName("Eliminar un deseo inexistente retorna mensaje de error")
    void eliminar_deseoInexistente_retornaError() {
        when(deseoProductoRepositorio.findById(999L)).thenReturn(Optional.empty());

        RespuestaGeneralDTO respuesta = deseoServicio.eliminar(999L);

        assertThat(respuesta.getMensaje()).contains("no encontrado");
        verify(deseoProductoRepositorio, never()).deleteById(any());
    }
}
