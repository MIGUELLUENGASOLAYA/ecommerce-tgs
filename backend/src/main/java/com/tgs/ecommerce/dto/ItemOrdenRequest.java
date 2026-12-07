package com.tgs.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemOrdenRequest(
        @NotNull(message = "es obligatorio") Long productoId,
        @NotNull(message = "es obligatoria") @Min(value = 1, message = "debe ser al menos 1") Integer cantidad
) {}