package com.tgs.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration   // clase de configuración de Spring
public class SecurityConfig {

    // TEMPORAL: permite todas las peticiones para probar el CRUD.
    // Se reemplaza por JWT cuando hagamos el login.
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())                           // desactiva CSRF (las APIs REST no lo usan)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());   // deja pasar todo
        return http.build();
    }
}