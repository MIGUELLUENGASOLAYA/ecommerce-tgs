package com.tgs.ecommerce.dto;

import jakarta.validation.constraints.NotNull;

public record EstadoRequest(@NotNull(message = "es obligatorio") Boolean activo) {}