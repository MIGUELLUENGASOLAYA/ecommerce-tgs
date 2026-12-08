package com.tgs.ecommerce.repository;

import com.tgs.ecommerce.entity.Producto;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

// Cada método es una "pieza" del WHERE. Si el filtro no llega, la pieza es "siempre verdadero" (no filtra).
public final class ProductoSpecifications {

    private ProductoSpecifications() {}   // clase de utilidades: no se instancia

    public static Specification<Producto> nombreContiene(String nombre) {       // WHERE lower(nombre) LIKE '%tec%'
        return (root, query, cb) -> (nombre == null || nombre.isBlank())
                ? cb.conjunction()
                : cb.like(cb.lower(root.get("nombre")), "%" + nombre.trim().toLowerCase() + "%");
    }

    public static Specification<Producto> categoriaIgual(String categoria) {    // WHERE lower(categoria) = 'hogar'
        return (root, query, cb) -> (categoria == null || categoria.isBlank())
                ? cb.conjunction()
                : cb.equal(cb.lower(root.get("categoria")), categoria.trim().toLowerCase());
    }

    public static Specification<Producto> precioDesde(BigDecimal min) {         // WHERE precio >= min
        return (root, query, cb) -> min == null ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.get("precio"), min);
    }

    public static Specification<Producto> precioHasta(BigDecimal max) {         // WHERE precio <= max
        return (root, query, cb) -> max == null ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.get("precio"), max);
    }

    public static Specification<Producto> activo(Boolean activo) {              // WHERE activo = true
        return (root, query, cb) -> activo == null ? cb.conjunction()
                : cb.equal(root.get("activo"), activo);
    }
}