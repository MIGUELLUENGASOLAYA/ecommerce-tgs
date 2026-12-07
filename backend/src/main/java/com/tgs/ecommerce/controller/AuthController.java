package com.tgs.ecommerce.controller;

import com.tgs.ecommerce.dto.RegistroRequest;
import com.tgs.ecommerce.dto.UsuarioResponse;
import com.tgs.ecommerce.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    // POST /api/auth/registro → 201, o 409 si el email ya existe
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrar(req));
    }

    // El login (POST /api/auth/login) lo agregamos en el Paso 5 con JWT
}