package com.tgs.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity                       // esta clase es una tabla
@Table(name = "productos")    // nombre de la tabla
@Getter @Setter               // Lombok genera getters y setters
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Producto extends Auditable {

    @Id                                                   // llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // la BD genera el id (1, 2, 3...)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, length = 60)
    private String categoria;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;                            // dinero → BigDecimal, nunca double

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;                        // para el reporte de "productos activos"
}