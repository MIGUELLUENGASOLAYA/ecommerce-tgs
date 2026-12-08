package com.tgs.ecommerce.repository;

import com.tgs.ecommerce.dto.ProductoVendidoResponse;
import com.tgs.ecommerce.entity.DetalleOrden;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Long> {

    // Top de productos más vendidos: agrupa las líneas por producto y suma las cantidades
    @Query("""
           select new com.tgs.ecommerce.dto.ProductoVendidoResponse(
                  p.id, p.nombre, sum(d.cantidad), sum(d.subtotal))
           from DetalleOrden d join d.producto p
           group by p.id, p.nombre
           order by sum(d.cantidad) desc
           """)
    List<ProductoVendidoResponse> topMasVendidos(Pageable limite);
}