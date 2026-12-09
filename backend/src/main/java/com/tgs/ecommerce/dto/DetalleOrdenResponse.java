package com.tgs.ecommerce.dto;

import java.math.BigDecimal;

public record DetalleOrdenResponse(
        Long productoId, String producto, Integer cantidad, BigDecimal precioUnitario, BigDecimal subtotal
) {}