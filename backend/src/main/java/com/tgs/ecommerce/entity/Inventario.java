package com.tgs.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventarios")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Inventario extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)                           // cada producto tiene UN inventario
    @JoinColumn(name = "producto_id", nullable = false, unique = true)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;                             // unidades disponibles
}