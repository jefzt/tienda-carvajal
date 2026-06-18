package com.carvajal.wishlist.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.carvajal.wishlist.dto.AgregarProductoDeseoDTO;
import com.carvajal.wishlist.dto.DeseoDetalleDTO;
import com.carvajal.wishlist.dto.ModificarUnidadesDTO;
import com.carvajal.wishlist.dto.MovimientoDTO;
import com.carvajal.wishlist.dto.RespuestaDTO;
import com.carvajal.wishlist.dto.RespuestaGeneralDTO;
import com.carvajal.wishlist.entity.DeseoProducto;
import com.carvajal.wishlist.entity.Producto;
import com.carvajal.wishlist.entity.RegistroMovimiento;
import com.carvajal.wishlist.repository.DeseoProductoRepositorio;
import com.carvajal.wishlist.repository.ProductoRepositorio;
import com.carvajal.wishlist.repository.RegistroMovimientoRepositorio;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeseoServicio {

    private final DeseoProductoRepositorio deseoProductoRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final RegistroMovimientoRepositorio registroMovimientoRepositorio;

    private static final String TIPO_AGREGADO = "AGREGADO";
    private static final String TIPO_ELIMINADO = "ELIMINADO";
    private static final String TIPO_ACTUALIZADO = "ACTUALIZADO";

    public RespuestaDTO<List<DeseoDetalleDTO>> obtenerLista(Long idCliente) {
        RespuestaDTO<List<DeseoDetalleDTO>> respuesta = new RespuestaDTO<>();

        List<DeseoProducto> deseos = deseoProductoRepositorio.findByIdCliente(idCliente);

        if (deseos.isEmpty()) {
            respuesta.setMensaje("Su lista de deseos está vacía");
            respuesta.setDatos(new ArrayList<>());
            return respuesta;
        }

        List<DeseoDetalleDTO> resultado = new ArrayList<>();

        for (DeseoProducto deseo : deseos) {
            Optional<Producto> productoOpt = productoRepositorio.findById(deseo.getIdProducto());
            if (productoOpt.isEmpty()) continue;

            Producto producto = productoOpt.get();

            DeseoDetalleDTO dto = new DeseoDetalleDTO();
            dto.setIdDeseo(deseo.getIdDeseo());
            dto.setIdProducto(producto.getIdProducto());
            dto.setNombreProducto(producto.getNombre());
            dto.setDescripcion(producto.getDescripcion());
            dto.setMarca(producto.getMarca());
            dto.setPrecio(producto.getPrecio());
            dto.setCantidadDisponible(producto.getCantidadDisponible());
            dto.setUnidades(deseo.getUnidades());
            dto.setFechaAgregado(deseo.getFechaAgregado());
            dto.setNota(deseo.getNota());

            if (producto.getCantidadDisponible() == null || producto.getCantidadDisponible() <= 0) {
                dto.setSinDisponibilidad(true);
                dto.setAlertaDisponibilidad("Este producto está agotado");
            } else if (producto.getCantidadDisponible() < deseo.getUnidades()) {
                dto.setSinDisponibilidad(true);
                dto.setAlertaDisponibilidad("Solo hay " + producto.getCantidadDisponible()
                        + " unidades disponibles (usted desea " + deseo.getUnidades() + ")");
            } else {
                dto.setSinDisponibilidad(false);
            }

            resultado.add(dto);
        }

        respuesta.setMensaje("Lista de deseos obtenida exitosamente");
        respuesta.setDatos(resultado);
        return respuesta;
    }

    public RespuestaGeneralDTO agregar(AgregarProductoDeseoDTO solicitud) {
        RespuestaGeneralDTO respuesta = new RespuestaGeneralDTO();

        Optional<Producto> productoOpt = productoRepositorio.findById(solicitud.getIdProducto());
        if (productoOpt.isEmpty()) {
            respuesta.setMensaje("Producto no encontrado en el catálogo");
            return respuesta;
        }

        Optional<DeseoProducto> existente = deseoProductoRepositorio
                .findByIdClienteAndIdProducto(solicitud.getIdCliente(), solicitud.getIdProducto());

        if (existente.isPresent()) {
            respuesta.setMensaje("Este producto ya está en su lista de deseos");
            return respuesta;
        }

        DeseoProducto deseo = new DeseoProducto();
        deseo.setIdCliente(solicitud.getIdCliente());
        deseo.setIdProducto(solicitud.getIdProducto());
        deseo.setUnidades(solicitud.getUnidades());
        deseo.setFechaAgregado(LocalDateTime.now());
        deseo.setNota(solicitud.getNota());
        deseoProductoRepositorio.save(deseo);

        guardarMovimiento(solicitud.getIdCliente(), solicitud.getIdProducto(),
                solicitud.getUnidades(), solicitud.getNota(), TIPO_AGREGADO);

        respuesta.setMensaje("Producto agregado a la lista de deseos exitosamente");
        return respuesta;
    }

    public RespuestaGeneralDTO actualizar(Long idDeseo, ModificarUnidadesDTO solicitud) {
        RespuestaGeneralDTO respuesta = new RespuestaGeneralDTO();

        Optional<DeseoProducto> deseoOpt = deseoProductoRepositorio.findById(idDeseo);
        if (deseoOpt.isEmpty()) {
            respuesta.setMensaje("Elemento de la lista de deseos no encontrado");
            return respuesta;
        }

        DeseoProducto deseo = deseoOpt.get();
        deseo.setUnidades(solicitud.getUnidades());
        deseo.setNota(solicitud.getNota());
        deseoProductoRepositorio.save(deseo);

        guardarMovimiento(deseo.getIdCliente(), deseo.getIdProducto(),
                solicitud.getUnidades(), solicitud.getNota(), TIPO_ACTUALIZADO);

        respuesta.setMensaje("Elemento de la lista de deseos actualizado exitosamente");
        return respuesta;
    }

    public RespuestaGeneralDTO eliminar(Long idDeseo) {
        RespuestaGeneralDTO respuesta = new RespuestaGeneralDTO();

        Optional<DeseoProducto> deseoOpt = deseoProductoRepositorio.findById(idDeseo);
        if (deseoOpt.isEmpty()) {
            respuesta.setMensaje("Elemento de la lista de deseos no encontrado");
            return respuesta;
        }

        DeseoProducto deseo = deseoOpt.get();
        guardarMovimiento(deseo.getIdCliente(), deseo.getIdProducto(),
                deseo.getUnidades(), deseo.getNota(), TIPO_ELIMINADO);

        deseoProductoRepositorio.deleteById(idDeseo);
        respuesta.setMensaje("Producto eliminado de la lista de deseos exitosamente");
        return respuesta;
    }

    public RespuestaDTO<List<MovimientoDTO>> obtenerMovimientos(Long idCliente) {
        RespuestaDTO<List<MovimientoDTO>> respuesta = new RespuestaDTO<>();

        List<RegistroMovimiento> movimientos = registroMovimientoRepositorio
                .findByIdClienteOrderByFechaMovimientoDesc(idCliente);
        List<MovimientoDTO> resultado = new ArrayList<>();

        for (RegistroMovimiento movimiento : movimientos) {
            MovimientoDTO dto = new MovimientoDTO();
            dto.setIdMovimiento(movimiento.getIdMovimiento());
            dto.setIdProducto(movimiento.getIdProducto());
            dto.setUnidades(movimiento.getUnidades());
            dto.setTipoMovimiento(movimiento.getTipoMovimiento());
            dto.setNota(movimiento.getNota());
            dto.setFechaMovimiento(movimiento.getFechaMovimiento());

            Optional<Producto> producto = productoRepositorio.findById(movimiento.getIdProducto());
            if (producto.isPresent()) {
                dto.setNombreProducto(producto.get().getNombre());
                dto.setMarca(producto.get().getMarca());
            } else {
                dto.setNombreProducto("(Producto no disponible)");
            }

            resultado.add(dto);
        }

        respuesta.setMensaje("Registro de movimientos obtenido exitosamente");
        respuesta.setDatos(resultado);
        return respuesta;
    }

    private void guardarMovimiento(Long idCliente, Long idProducto, Integer unidades,
                                    String nota, String tipoMovimiento) {
        RegistroMovimiento movimiento = new RegistroMovimiento();
        movimiento.setIdCliente(idCliente);
        movimiento.setIdProducto(idProducto);
        movimiento.setUnidades(unidades);
        movimiento.setNota(nota);
        movimiento.setTipoMovimiento(tipoMovimiento);
        movimiento.setFechaMovimiento(LocalDateTime.now());
        registroMovimientoRepositorio.save(movimiento);
    }
}