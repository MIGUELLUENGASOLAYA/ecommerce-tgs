package com.tgs.ecommerce.repository;

import com.tgs.ecommerce.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);   // para el login

    boolean existsByEmail(String email);           // para no registrar dos veces el mismo email
}