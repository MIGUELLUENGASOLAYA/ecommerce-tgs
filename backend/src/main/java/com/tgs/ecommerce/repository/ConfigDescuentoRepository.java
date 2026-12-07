package com.tgs.ecommerce.repository;

import com.tgs.ecommerce.entity.ConfigDescuento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ConfigDescuentoRepository extends JpaRepository<ConfigDescuento, Long> {

    // la configuración activa más reciente
    Optional<ConfigDescuento> findFirstByActivoTrueOrderByIdDesc();
}