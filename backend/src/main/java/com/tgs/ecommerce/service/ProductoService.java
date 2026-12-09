package com.tgs.ecommerce.service;

import com.tgs.ecommerce.dto.ProductoRequest;
import com.tgs.ecommerce.dto.ProductoResponse;
import com.tgs.ecommerce.entity.Inventario;
import com.tgs.ecommerce.entity.Producto;
import com.tgs.ecommerce.exception.RecursoNoEncontradoException;
import com.tgs.ecommerce.repository.InventarioRepository;
import com.tgs.ecommerce.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tgs.ecommerce.repository.ProductoSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;

import java.util.List;

@Service                    // le dice a Spring: "esta clase es un servicio, adminístrala tú"
@RequiredArgsConstructor    // Lombok: constructor para inyectar los repositorios
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;

    // ---------- CONSULTAR ----------

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll()      // trae todas las entidades
                .stream()
                .map(this::toResponse)           // convierte cada una a DTO
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarActivos() {
        return productoRepository.findByActivoTrue().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> buscar(String nombre, String categoria,
                                         BigDecimal precioMin, BigDecimal precioMax, Boolean activo) {
        Specification<Producto> filtro = Specification.allOf(          // une todas las piezas con AND
                ProductoSpecifications.nombreContiene(nombre),
                ProductoSpecifications.categoriaIgual(categoria),
                ProductoSpecifications.precioDesde(precioMin),
                ProductoSpecifications.precioHasta(precioMax),
                ProductoSpecifications.activo(activo));
        return productoRepository.findAll(filtro, Sort.by("nombre")).stream()   // ordenado por nombre
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    // ---------- CREAR ----------

    @Transactional   // todo o nada: producto + inventario
    public ProductoResponse crear(ProductoRequest req) {
        Producto producto = Producto.builder()   // @Builder de Lombok
                .nombre(req.nombre())
                .descripcion(req.descripcion())
                .categoria(req.categoria())
                .precio(req.precio())
                .build();
        productoRepository.save(producto);       // INSERT en productos

        Inventario inventario = Inventario.builder()
                .producto(producto)
                .cantidad(req.stock())
                .build();
        inventarioRepository.save(inventario);   // INSERT en inventarios

        return toResponse(producto);
    }

    // ---------- ACTUALIZAR ----------

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto producto = buscar(id);          // si no existe → 404
        producto.setNombre(req.nombre());
        producto.setDescripcion(req.descripcion());
        producto.setCategoria(req.categoria());
        producto.setPrecio(req.precio());
        inventarioDe(producto).setCantidad(req.stock());
        // No hace falta save(): al terminar el método, @Transactional guarda los cambios
        return toResponse(producto);
    }

    @Transactional
    public ProductoResponse actualizarStock(Long id, Integer cantidad) {
        Producto producto = buscar(id);
        inventarioDe(producto).setCantidad(cantidad);
        return toResponse(producto);
    }

    // ---------- ELIMINAR (borrado lógico) ----------

    @Transactional
    public void eliminar(Long id) {
        buscar(id).setActivo(false);             // UPDATE activo = false, no DELETE
    }

    // ---------- MÉTODOS DE APOYO (privados) ----------

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no encontrado"));
    }

    private Inventario inventarioDe(Producto producto) {
        return inventarioRepository.findByProductoId(producto.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Inventario del producto " + producto.getId() + " no encontrado"));
    }

    private ProductoResponse toResponse(Producto p) {
        Integer stock = inventarioRepository.findByProductoId(p.getId())
                .map(Inventario::getCantidad)
                .orElse(0);
        return new ProductoResponse(p.getId(), p.getNombre(), p.getDescripcion(),
                p.getCategoria(), p.getPrecio(), p.getActivo(), stock);
    }
}