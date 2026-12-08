package com.tgs.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordenes")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Orden extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)                       // muchas órdenes → un cliente
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fecha;                       // cuándo se registró (clave para el descuento por rango)

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;                       // suma de los detalles, sin descuento

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeDescuento;            // ej: 15.00 = 15 %

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal valorDescuento;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total;                          // subtotal - descuento

    @Builder.Default
    @Column(nullable = false)
    private Boolean aleatoria = false;                 // ¿fue un "pedido aleatorio"?

    // Una orden tiene muchos detalles.
    // cascade = ALL: al guardar la orden se guardan sus detalles.
    // orphanRemoval: si se quita un detalle de la lista, se borra de la BD.
    @Builder.Default
    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleOrden> detalles = new ArrayList<>();

    // Método de ayuda: agrega un detalle y enlaza las dos puntas de la relación
    public void agregarDetalle(DetalleOrden detalle) {
        detalle.setOrden(this);
        this.detalles.add(detalle);
    }
}