package com.tgs.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "detalles_orden")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DetalleOrden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)                       // muchos detalles → una orden
    @JoinColumn(name = "orden_id", nullable = false)
    private Orden orden;

    @ManyToOne(optional = false)                       // muchos detalles → un producto
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;                 // precio AL MOMENTO de la compra

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;                       // cantidad × precioUnitario
}