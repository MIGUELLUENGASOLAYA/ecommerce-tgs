package com.tgs.ecommerce.controller;

import com.tgs.ecommerce.dto.ProductoRequest;
import com.tgs.ecommerce.dto.ProductoResponse;
import com.tgs.ecommerce.dto.StockRequest;
import com.tgs.ecommerce.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

import java.util.List;

@RestController                    // responde JSON
@RequestMapping("/api/productos")  // ruta base de todos los endpoints
@RequiredArgsConstructor           // inyecta el servicio
public class ProductoController {

    private final ProductoService service;

    // GET /api/productos → 200 con la lista
    @GetMapping
    public List<ProductoResponse> listar() {
        return service.listar();
    }

    // GET /api/productos/buscar?nombre=&categoria=&precioMin=&precioMax=&activo=
    @GetMapping("/buscar")
    public List<ProductoResponse> buscar(
            @RequestParam(name = "nombre", required = false) String nombre,
            @RequestParam(name = "categoria", required = false) String categoria,
            @RequestParam(name = "precioMin", required = false) BigDecimal precioMin,
            @RequestParam(name = "precioMax", required = false) BigDecimal precioMax,
            @RequestParam(name = "activo", defaultValue = "true") Boolean activo) {    // por defecto, solo activos
        return service.buscar(nombre, categoria, precioMin, precioMax, activo);
    }

    // GET /api/productos/1 → 200, o 404 si no existe
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable("id") Long id) {
        return service.obtener(id);
    }

    // POST /api/productos → 201 Created, o 400 si los datos fallan
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    // PUT /api/productos/1 → 200, reemplaza todos los datos
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable("id") Long id,
                                       @Valid @RequestBody ProductoRequest req) {
        return service.actualizar(id, req);
    }

    // PATCH /api/productos/1/stock → 200, cambia solo el inventario
    @PatchMapping("/{id}/stock")
    public ProductoResponse actualizarStock(@PathVariable("id") Long id,
                                            @Valid @RequestBody StockRequest req) {
        return service.actualizarStock(id, req.cantidad());
    }

    // DELETE /api/productos/1 → 204 No Content (borrado lógico)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}