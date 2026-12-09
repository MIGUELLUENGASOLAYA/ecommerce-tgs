package com.tgs.ecommerce.controller;

import com.tgs.ecommerce.dto.LoginRequest;
import com.tgs.ecommerce.dto.LoginResponse;
import com.tgs.ecommerce.dto.RegistroRequest;
import com.tgs.ecommerce.dto.UsuarioResponse;
import com.tgs.ecommerce.service.AuthService;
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
    private final AuthService authService;

    // POST /api/auth/registro → 201, o 409 si el email ya existe
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrar(req));
    }

    // POST /api/auth/login → 200 con el token, o 401 si las credenciales fallan
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }
}