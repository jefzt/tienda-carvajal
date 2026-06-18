package com.carvajal.wishlist.controller;

import com.carvajal.wishlist.dto.AgregarProductoDeseoDTO;
import com.carvajal.wishlist.dto.DeseoDetalleDTO;
import com.carvajal.wishlist.dto.RespuestaDTO;
import com.carvajal.wishlist.dto.RespuestaGeneralDTO;
import com.carvajal.wishlist.service.DeseoServicio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integracion del DeseoControlador.
 * Usa @WebMvcTest para levantar solo la capa web (sin BD) y MockMvc para llamar endpoints.
 */
@WebMvcTest(DeseoControlador.class)
class DeseoControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeseoServicio deseoServicio;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /deseos/{idCliente} retorna 200 y la lista del cliente")
    void obtenerLista_retorna200ConDatos() throws Exception {
        DeseoDetalleDTO detalle = new DeseoDetalleDTO();
        detalle.setIdDeseo(1L);
        detalle.setNombreProducto("Smartphone Galaxy A55");
        detalle.setUnidades(2);

        RespuestaDTO<List<DeseoDetalleDTO>> respuesta = new RespuestaDTO<>();
        respuesta.setMensaje("Lista de deseos obtenida exitosamente");
        respuesta.setDatos(Arrays.asList(detalle));

        when(deseoServicio.obtenerLista(eq(1L))).thenReturn(respuesta);

        mockMvc.perform(get("/deseos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Lista de deseos obtenida exitosamente"))
                .andExpect(jsonPath("$.datos[0].nombreProducto").value("Smartphone Galaxy A55"))
                .andExpect(jsonPath("$.datos[0].unidades").value(2));
    }

    @Test
    @DisplayName("GET /deseos/{idCliente} con lista vacia retorna 200 con datos vacios")
    void obtenerLista_listaVacia_retorna200() throws Exception {
        RespuestaDTO<List<DeseoDetalleDTO>> respuesta = new RespuestaDTO<>();
        respuesta.setMensaje("Su lista de deseos está vacía");
        respuesta.setDatos(new ArrayList<>());

        when(deseoServicio.obtenerLista(eq(99L))).thenReturn(respuesta);

        mockMvc.perform(get("/deseos/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos").isArray())
                .andExpect(jsonPath("$.datos").isEmpty());
    }

    @Test
    @DisplayName("POST /deseos/agregar con payload valido retorna 201")
    void agregar_payloadValido_retorna201() throws Exception {
        AgregarProductoDeseoDTO solicitud = new AgregarProductoDeseoDTO();
        solicitud.setIdCliente(1L);
        solicitud.setIdProducto(1L);
        solicitud.setUnidades(2);
        solicitud.setNota("Para regalo");

        RespuestaGeneralDTO respuesta = new RespuestaGeneralDTO();
        respuesta.setMensaje("Producto agregado a la lista de deseos exitosamente");

        when(deseoServicio.agregar(any(AgregarProductoDeseoDTO.class))).thenReturn(respuesta);

        mockMvc.perform(post("/deseos/agregar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitud)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Producto agregado a la lista de deseos exitosamente"));
    }

    @Test
    @DisplayName("POST /deseos/agregar con payload invalido (sin nota) retorna 400")
    void agregar_payloadInvalido_retorna400() throws Exception {
        AgregarProductoDeseoDTO solicitud = new AgregarProductoDeseoDTO();
        solicitud.setIdCliente(1L);
        solicitud.setIdProducto(1L);
        solicitud.setUnidades(2);
        // No setea la nota - debe fallar por @NotBlank

        mockMvc.perform(post("/deseos/agregar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitud)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /deseos/eliminar/{idDeseo} retorna 200 con el mensaje del servicio")
    void eliminar_deseoExistente_retorna200() throws Exception {
        RespuestaGeneralDTO respuesta = new RespuestaGeneralDTO();
        respuesta.setMensaje("Producto eliminado de la lista de deseos exitosamente");

        when(deseoServicio.eliminar(eq(1L))).thenReturn(respuesta);

        mockMvc.perform(delete("/deseos/eliminar/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Producto eliminado de la lista de deseos exitosamente"));
    }
}
