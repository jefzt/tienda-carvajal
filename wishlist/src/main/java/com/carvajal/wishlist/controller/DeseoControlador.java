package com.carvajal.wishlist.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carvajal.wishlist.dto.AgregarProductoDeseoDTO;
import com.carvajal.wishlist.dto.DeseoDetalleDTO;
import com.carvajal.wishlist.dto.ModificarUnidadesDTO;
import com.carvajal.wishlist.dto.MovimientoDTO;
import com.carvajal.wishlist.dto.RespuestaDTO;
import com.carvajal.wishlist.dto.RespuestaGeneralDTO;
import com.carvajal.wishlist.service.DeseoServicio;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/deseos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DeseoControlador {

    private final DeseoServicio deseoServicio;

    @GetMapping("/{idCliente}")
    public RespuestaDTO<List<DeseoDetalleDTO>> obtenerLista(@PathVariable Long idCliente) {
        return deseoServicio.obtenerLista(idCliente);
    }

    @PostMapping("/agregar")
    public ResponseEntity<RespuestaGeneralDTO> agregar(
            @Valid @RequestBody AgregarProductoDeseoDTO solicitud) {
        try {
            RespuestaGeneralDTO respuesta = deseoServicio.agregar(solicitud);
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PutMapping("/actualizar/{idDeseo}")
    public RespuestaGeneralDTO actualizar(
            @PathVariable Long idDeseo,
            @Valid @RequestBody ModificarUnidadesDTO solicitud) {
        return deseoServicio.actualizar(idDeseo, solicitud);
    }

    @DeleteMapping("/eliminar/{idDeseo}")
    public RespuestaGeneralDTO eliminar(@PathVariable Long idDeseo) {
        return deseoServicio.eliminar(idDeseo);
    }

    @GetMapping("/movimientos/{idCliente}")
    public RespuestaDTO<List<MovimientoDTO>> obtenerMovimientos(@PathVariable Long idCliente) {
        return deseoServicio.obtenerMovimientos(idCliente);
    }
}