package com.tgs.ecommerce.service;

import com.tgs.ecommerce.dto.LoginRequest;
import com.tgs.ecommerce.dto.LoginResponse;
import com.tgs.ecommerce.dto.UsuarioResponse;
import com.tgs.ecommerce.entity.Usuario;
import com.tgs.ecommerce.exception.CredencialesInvalidasException;
import com.tgs.ecommerce.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByEmail(req.email().trim().toLowerCase())
                .filter(Usuario::getActivo)                                             // debe estar activo
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))  // la clave debe coincidir
                .orElseThrow(() -> new CredencialesInvalidasException("Email o contraseña incorrectos"));

        String token = jwtService.generarToken(usuario);
        UsuarioResponse datos = new UsuarioResponse(usuario.getId(), usuario.getNombre(),
                usuario.getEmail(), usuario.getRol(), usuario.getActivo());

        return new LoginResponse(token, "Bearer", jwtService.getExpiracionMinutos(), datos);
    }
}