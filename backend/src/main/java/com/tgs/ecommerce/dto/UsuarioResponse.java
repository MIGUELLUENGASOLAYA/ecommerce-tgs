package com.tgs.ecommerce.dto;

import com.tgs.ecommerce.entity.Rol;

public record UsuarioResponse(Long id, String nombre, String email, Rol rol, Boolean activo) {}