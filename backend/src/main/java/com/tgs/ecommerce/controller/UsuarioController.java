package com.tgs.ecommerce.controller;

import com.tgs.ecommerce.dto.*;
import com.tgs.ecommerce.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping                                            // listar
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")                                   // consultar uno
    public UsuarioResponse obtener(@PathVariable("id") Long id) {
        return usuarioService.obtener(id);
    }

    @PostMapping                                           // crear con rol (ADMIN)
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioCrearRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(req));
    }

    @PatchMapping("/{id}/rol")                             // cambiar rol
    public UsuarioResponse cambiarRol(@PathVariable("id") Long id, @Valid @RequestBody CambioRolRequest req) {
        return usuarioService.cambiarRol(id, req.rol());
    }

    @PatchMapping("/{id}/estado")                          // activar / desactivar
    public UsuarioResponse cambiarEstado(@PathVariable("id") Long id, @Valid @RequestBody EstadoRequest req) {
        return usuarioService.cambiarEstado(id, req.activo());
    }
}