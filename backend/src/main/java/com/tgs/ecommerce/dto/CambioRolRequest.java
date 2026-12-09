package com.tgs.ecommerce.dto;

import com.tgs.ecommerce.entity.Rol;
import jakarta.validation.constraints.NotNull;

public record CambioRolRequest(@NotNull(message = "es obligatorio") Rol rol) {}