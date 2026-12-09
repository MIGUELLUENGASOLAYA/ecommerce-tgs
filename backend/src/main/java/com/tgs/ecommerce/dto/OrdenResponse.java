package com.tgs.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdenResponse(
        Long id,
        Long usuarioId,
        String cliente,
        LocalDateTime fecha,
        Boolean aleatoria,
        BigDecimal subtotal,
        BigDecimal porcentajeDescuento,
        BigDecimal valorDescuento,
        BigDecimal total,
        List<DetalleOrdenResponse> detalles
) {}