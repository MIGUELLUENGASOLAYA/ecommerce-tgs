package com.tgs.ecommerce.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    @Value("${app.jwt.secret}")          // lee la clave de application.properties
    private String secret;

    // ---------- REGLAS DE ACCESO ----------
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // sin sesiones: JWT
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()                         // registro y login: públicos
                        .requestMatchers("/error").permitAll()                               // ver errores inesperados (500) sin taparlos con 401
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()    // ver el catálogo: público
                        .requestMatchers("/api/productos/**").hasRole("ADMIN")               // crear/editar/eliminar: ADMIN
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")                // gestión de usuarios: ADMIN

                        .requestMatchers(HttpMethod.GET, "/api/ordenes").hasRole("ADMIN")    // ver TODAS las órdenes: ADMIN

                        .requestMatchers("/api/reportes/**").hasRole("ADMIN")                // reportes: solo ADMIN

                        .anyRequest().authenticated()                                        // lo demás: con token
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));    // valida el token
        return http.build();
    }

    // ---------- CONTRASEÑAS ----------
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ---------- JWT: firmar y validar ----------
    @Bean
    JwtEncoder jwtEncoder() {                                  // crea y firma tokens (login)
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey()));
    }

    @Bean
    JwtDecoder jwtDecoder() {                                  // valida firma y vencimiento en cada petición
        return NimbusJwtDecoder.withSecretKey(secretKey()).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // Lee el claim "rol" del token y lo convierte en ROLE_ADMIN / ROLE_CLIENTE para hasRole(...)
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }

    private SecretKey secretKey() {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}