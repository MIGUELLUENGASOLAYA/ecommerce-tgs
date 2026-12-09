package com.tgs.ecommerce.dto;

public record LoginResponse(
        String token,              // el JWT
        String tipo,               // "Bearer"
        long expiraEnMinutos,      // 120
        UsuarioResponse usuario    // datos del usuario (sin contraseña)
) {}