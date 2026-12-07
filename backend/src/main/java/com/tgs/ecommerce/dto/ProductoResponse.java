package com.tgs.ecommerce.dto;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        String categoria,
        BigDecimal precio,
        Boolean activo,
        Integer stock
) {}