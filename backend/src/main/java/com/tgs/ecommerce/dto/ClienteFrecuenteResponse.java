package com.tgs.ecommerce.dto;

import java.math.BigDecimal;

public record ClienteFrecuenteResponse(
        Long usuarioId,
        String nombre,
        String email,
        Long cantidadOrdenes,        // cuántas compras ha hecho
        BigDecimal totalComprado     // suma de lo que pagó (con descuentos)
) {}