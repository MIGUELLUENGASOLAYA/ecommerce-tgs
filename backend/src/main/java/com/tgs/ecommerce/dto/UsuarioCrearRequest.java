package com.tgs.ecommerce.dto;

import com.tgs.ecommerce.entity.Rol;
import jakarta.validation.constraints.*;

public record UsuarioCrearRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "es obligatorio") @Email(message = "no es válido") @Size(max = 120) String email,
        @NotBlank(message = "es obligatoria") @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres") String password,
        @NotNull(message = "es obligatorio") Rol rol
) {}