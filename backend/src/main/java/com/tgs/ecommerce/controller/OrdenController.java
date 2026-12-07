package com.tgs.ecommerce.controller;

import com.tgs.ecommerce.dto.OrdenRequest;
import com.tgs.ecommerce.dto.OrdenResponse;
import com.tgs.ecommerce.service.OrdenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService ordenService;

    // POST /api/ordenes → crea una orden con los productos elegidos
    @PostMapping
    public ResponseEntity<OrdenResponse> crear(@AuthenticationPrincipal Jwt jwt,
                                               @Valid @RequestBody OrdenRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ordenService.crear(jwt.getSubject(), req.items(), false));   // getSubject() = email del token
    }

    // POST /api/ordenes/aleatoria?productos=3 → el sistema elige productos al azar (50 %)
    @PostMapping("/aleatoria")
    public ResponseEntity<OrdenResponse> crearAleatoria(@AuthenticationPrincipal Jwt jwt,
                                                        @RequestParam(name = "productos", defaultValue = "3") int productos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenService.crearAleatoria(jwt.getSubject(), productos));
    }

    // GET /api/ordenes/mias → las órdenes del usuario del token
    @GetMapping("/mias")
    public List<OrdenResponse> mias(@AuthenticationPrincipal Jwt jwt) {
        return ordenService.listarMias(jwt.getSubject());
    }

    // GET /api/ordenes → todas (solo ADMIN, ver SecurityConfig)
    @GetMapping
    public List<OrdenResponse> todas() {
        return ordenService.listarTodas();
    }
}