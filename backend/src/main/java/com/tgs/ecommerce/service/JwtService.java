package com.tgs.ecommerce.service;

import com.tgs.ecommerce.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;                 // el @Bean de SecurityConfig

    @Value("${app.jwt.expiracion-minutos}")
    private long expiracionMinutos;

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();

        // El "payload": los datos que viajan dentro del token
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("ecommerce-tgs")                                   // quién emite el token
                .issuedAt(ahora)                                           // cuándo se creó
                .expiresAt(ahora.plus(expiracionMinutos, ChronoUnit.MINUTES))  // cuándo vence
                .subject(usuario.getEmail())                               // a quién pertenece
                .claim("id", usuario.getId())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().name())                     // "ADMIN" o "CLIENTE" → hasRole(...)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();    // algoritmo de firma
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getExpiracionMinutos() {
        return expiracionMinutos;
    }
}