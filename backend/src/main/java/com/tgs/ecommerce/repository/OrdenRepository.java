package com.tgs.ecommerce.repository;

import com.tgs.ecommerce.entity.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.tgs.ecommerce.dto.ClienteFrecuenteResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    long countByUsuarioId(Long usuarioId);                          // ¿cuántas órdenes tiene? → cliente frecuente

    List<Orden> findByUsuarioIdOrderByFechaDesc(Long usuarioId);    // "mis órdenes"

    List<Orden> findAllByOrderByFechaDesc();                        // todas (ADMIN)

    // Top de clientes frecuentes: agrupa las órdenes por usuario y las cuenta
    @Query("""
           select new com.tgs.ecommerce.dto.ClienteFrecuenteResponse(
                  u.id, u.nombre, u.email, count(o), sum(o.total))
           from Orden o join o.usuario u
           group by u.id, u.nombre, u.email
           order by count(o) desc
           """)
    List<ClienteFrecuenteResponse> topClientesFrecuentes(Pageable limite);
}