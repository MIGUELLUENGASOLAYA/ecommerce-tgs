package com.tgs.ecommerce.service;

import com.tgs.ecommerce.dto.DetalleOrdenResponse;
import com.tgs.ecommerce.dto.ItemOrdenRequest;
import com.tgs.ecommerce.dto.OrdenResponse;
import com.tgs.ecommerce.entity.*;
import com.tgs.ecommerce.exception.ConflictoException;
import com.tgs.ecommerce.exception.RecursoNoEncontradoException;
import com.tgs.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final ConfigDescuentoRepository configDescuentoRepository;
    private final DescuentoService descuentoService;

    // ---------- CREAR ORDEN NORMAL ----------
    @Transactional
    public OrdenResponse crear(String email, List<ItemOrdenRequest> items, boolean aleatoria) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + email + " no encontrado"));

        // Se cuentan las órdenes ANTES de crear esta (las "previas")
        long ordenesPrevias = ordenRepository.countByUsuarioId(usuario.getId());
        LocalDateTime ahora = LocalDateTime.now();

        Orden orden = Orden.builder()
                .usuario(usuario).fecha(ahora).aleatoria(aleatoria)
                .subtotal(BigDecimal.ZERO).porcentajeDescuento(BigDecimal.ZERO)
                .valorDescuento(BigDecimal.ZERO).total(BigDecimal.ZERO)
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemOrdenRequest item : items) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + item.productoId() + " no encontrado"));
            if (!producto.getActivo()) {
                throw new ConflictoException("El producto " + producto.getNombre() + " no está disponible");
            }

            Inventario inventario = inventarioRepository.findByProductoId(producto.getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Inventario del producto " + producto.getId() + " no encontrado"));
            if (inventario.getCantidad() < item.cantidad()) {
                throw new ConflictoException("Stock insuficiente para " + producto.getNombre()
                        + ": disponible " + inventario.getCantidad() + ", solicitado " + item.cantidad());
            }
            inventario.setCantidad(inventario.getCantidad() - item.cantidad());   // descuenta el stock

            BigDecimal subtotalLinea = producto.getPrecio().multiply(BigDecimal.valueOf(item.cantidad()));
            orden.agregarDetalle(DetalleOrden.builder()
                    .producto(producto)
                    .cantidad(item.cantidad())
                    .precioUnitario(producto.getPrecio())      // "foto" del precio de hoy
                    .subtotal(subtotalLinea)
                    .build());
            subtotal = subtotal.add(subtotalLinea);
        }

        // ---------- DESCUENTOS ----------
        boolean enRango = configDescuentoRepository.findFirstByActivoTrueOrderByIdDesc()
                .map(c -> descuentoService.estaEnRango(ahora, c.getFechaInicio(), c.getFechaFin()))
                .orElse(false);                                                   // sin configuración: no hay rango
        boolean frecuente = descuentoService.esClienteFrecuente(ordenesPrevias);
        BigDecimal porcentaje = descuentoService.calcularPorcentaje(enRango, aleatoria, frecuente);
        BigDecimal valorDescuento = descuentoService.calcularValorDescuento(subtotal, porcentaje);

        orden.setSubtotal(subtotal);
        orden.setPorcentajeDescuento(porcentaje);
        orden.setValorDescuento(valorDescuento);
        orden.setTotal(subtotal.subtract(valorDescuento));

        return toResponse(ordenRepository.save(orden));     // cascade: guarda la orden Y sus detalles
    }

    // ---------- PEDIDO ALEATORIO ----------
    @Transactional
    public OrdenResponse crearAleatoria(String email, int cantidadProductos) {
        // Productos activos que tengan stock
        List<Producto> disponibles = new ArrayList<>(productoRepository.findByActivoTrue().stream()
                .filter(p -> inventarioRepository.findByProductoId(p.getId())
                        .map(i -> i.getCantidad() > 0).orElse(false))
                .toList());
        if (disponibles.isEmpty()) {
            throw new ConflictoException("No hay productos con stock para un pedido aleatorio");
        }
        Collections.shuffle(disponibles);                    // los mezcla al azar
        List<ItemOrdenRequest> items = disponibles.stream()
                .limit(cantidadProductos)                     // toma los primeros N
                .map(p -> new ItemOrdenRequest(p.getId(), 1)) // 1 unidad de cada uno
                .toList();
        return crear(email, items, true);                     // reutiliza toda la lógica, marcada como aleatoria
    }

    // ---------- CONSULTAR ----------
    @Transactional(readOnly = true)
    public List<OrdenResponse> listarMias(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + email + " no encontrado"));
        return ordenRepository.findByUsuarioIdOrderByFechaDesc(usuario.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listarTodas() {
        return ordenRepository.findAllByOrderByFechaDesc().stream().map(this::toResponse).toList();
    }

    // ---------- apoyo ----------
    private OrdenResponse toResponse(Orden o) {
        List<DetalleOrdenResponse> detalles = o.getDetalles().stream()
                .map(d -> new DetalleOrdenResponse(d.getProducto().getId(), d.getProducto().getNombre(),
                        d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()))
                .toList();
        return new OrdenResponse(o.getId(), o.getUsuario().getId(), o.getUsuario().getNombre(), o.getFecha(),
                o.getAleatoria(), o.getSubtotal(), o.getPorcentajeDescuento(), o.getValorDescuento(),
                o.getTotal(), detalles);
    }
}