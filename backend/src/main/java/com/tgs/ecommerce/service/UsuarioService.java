package com.tgs.ecommerce.service;

import com.tgs.ecommerce.dto.RegistroRequest;
import com.tgs.ecommerce.dto.UsuarioCrearRequest;
import com.tgs.ecommerce.dto.UsuarioResponse;
import com.tgs.ecommerce.entity.Rol;
import com.tgs.ecommerce.entity.Usuario;
import com.tgs.ecommerce.exception.ConflictoException;
import com.tgs.ecommerce.exception.RecursoNoEncontradoException;
import com.tgs.ecommerce.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;          // el @Bean de SecurityConfig

    // Registro público: SIEMPRE crea un CLIENTE
    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        return crearUsuario(req.nombre(), req.email(), req.password(), Rol.CLIENTE);
    }

    // Creación por un ADMIN: él elige el rol
    @Transactional
    public UsuarioResponse crear(UsuarioCrearRequest req) {
        return crearUsuario(req.nombre(), req.email(), req.password(), req.rol());
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public UsuarioResponse cambiarRol(Long id, Rol rol) {
        Usuario usuario = buscar(id);
        usuario.setRol(rol);
        return toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Long id, Boolean activo) {
        Usuario usuario = buscar(id);
        usuario.setActivo(activo);
        return toResponse(usuario);
    }

    // ---------- apoyo ----------

    private UsuarioResponse crearUsuario(String nombre, String email, String password, Rol rol) {
        String emailNormalizado = email.trim().toLowerCase();     // "Ana@Mail.com " → "ana@mail.com"
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new ConflictoException("Ya existe un usuario con el email " + emailNormalizado);   // → 409
        }
        Usuario usuario = Usuario.builder()
                .nombre(nombre)
                .email(emailNormalizado)
                .password(passwordEncoder.encode(password))       // se guarda CIFRADA
                .rol(rol)
                .build();
        return toResponse(usuarioRepository.save(usuario));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no encontrado"));
    }

    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getActivo());
    }
}