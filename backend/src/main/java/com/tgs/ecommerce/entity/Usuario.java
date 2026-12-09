package com.tgs.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "usuarios")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Usuario extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120)   // el email no se puede repetir
    private String email;

    @Column(nullable = false)
    private String password;                                  // se guarda CIFRADA (BCrypt)

    @Enumerated(EnumType.STRING)                              // guarda "ADMIN" o "CLIENTE" como texto
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;                            // desactivar en vez de borrar
}