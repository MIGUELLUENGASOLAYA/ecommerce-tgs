package com.tgs.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockRequest(

        @NotNull(message = "es obligatoria")
        @Min(value = 0, message = "no puede ser negativa")
        Integer cantidad
) {}