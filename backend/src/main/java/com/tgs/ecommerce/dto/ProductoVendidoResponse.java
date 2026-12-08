package com.tgs.ecommerce.dto;

import java.math.BigDecimal;

public record ProductoVendidoResponse(
        Long productoId,
        String nombre,
        Long unidadesVendidas,       // suma de las cantidades
        BigDecimal valorVendido      // suma de los subtotales (antes de descuentos)
) {}