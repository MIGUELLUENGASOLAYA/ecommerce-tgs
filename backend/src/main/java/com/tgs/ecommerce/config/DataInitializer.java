package com.tgs.ecommerce.config;

import com.tgs.ecommerce.entity.ConfigDescuento;
import com.tgs.ecommerce.entity.Rol;
import com.tgs.ecommerce.entity.Usuario;
import com.tgs.ecommerce.repository.ConfigDescuentoRepository;
import com.tgs.ecommerce.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j                    // Lombok: crea el "log" para escribir en consola
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {   // se ejecuta una vez al arrancar

    private final UsuarioRepository usuarioRepository;
    private final ConfigDescuentoRepository configDescuentoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByEmail("admin@tgs.com")) {
            usuarioRepository.save(Usuario.builder()
                    .nombre("Administrador").email("admin@tgs.com")
                    .password(passwordEncoder.encode("Admin1234"))
                    .rol(Rol.ADMIN).build());
            log.info("Usuario ADMIN inicial creado: admin@tgs.com");
        }
        if (configDescuentoRepository.count() == 0) {
            configDescuentoRepository.save(ConfigDescuento.builder()
                    .fechaInicio(LocalDateTime.now().minusDays(1))
                    .fechaFin(LocalDateTime.now().plusDays(30))
                    .build());
            log.info("Rango de descuento inicial creado: desde ayer hasta dentro de 30 días");
        }
    }
}