package com.tgs.ecommerce.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoRequest(

        @NotBlank(message = "es obligatorio")
        @Size(max = 120)
        String nombre,

        @Size(max = 500)
        String descripcion,

        @NotBlank(message = "es obligatoria")
        @Size(max = 60)
        String categoria,

        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.01", message = "debe ser mayor a 0")
        BigDecimal precio,

        @NotNull(message = "es obligatorio")
        @Min(value = 0, message = "no puede ser negativo")
        Integer stock
) {}