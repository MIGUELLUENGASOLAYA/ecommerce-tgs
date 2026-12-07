package com.tgs.ecommerce.repository;

import com.tgs.ecommerce.entity.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    long countByUsuarioId(Long usuarioId);                          // ¿cuántas órdenes tiene? → cliente frecuente

    List<Orden> findByUsuarioIdOrderByFechaDesc(Long usuarioId);    // "mis órdenes"

    List<Orden> findAllByOrderByFechaDesc();                        // todas (ADMIN)
}