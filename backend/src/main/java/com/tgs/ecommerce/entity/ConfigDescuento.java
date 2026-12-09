package com.tgs.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "config_descuento")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ConfigDescuento extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fechaInicio;      // desde cuándo aplica el descuento

    @Column(nullable = false)
    private LocalDateTime fechaFin;         // hasta cuándo

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;
}