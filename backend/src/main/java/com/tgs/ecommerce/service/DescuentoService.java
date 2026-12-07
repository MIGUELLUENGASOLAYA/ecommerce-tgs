package com.tgs.ecommerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Reglas de descuento (supuestos documentados en el README):
 *  - Fuera del rango de fechas: 0 %.
 *  - Dentro del rango: 10 %. Si es pedido aleatorio: 50 % (reemplaza al 10 %).
 *  - Cliente frecuente: +5 % adicional (solo dentro del rango).
 */
@Service
public class DescuentoService {

    private final BigDecimal porcentajeRango;
    private final BigDecimal porcentajeAleatorio;
    private final BigDecimal porcentajeFrecuente;
    private final long minimoOrdenesFrecuente;

    // Los valores llegan desde application.properties
    public DescuentoService(@Value("${app.descuentos.rango}") BigDecimal porcentajeRango,
                            @Value("${app.descuentos.aleatorio}") BigDecimal porcentajeAleatorio,
                            @Value("${app.descuentos.cliente-frecuente}") BigDecimal porcentajeFrecuente,
                            @Value("${app.descuentos.minimo-ordenes-frecuente}") long minimoOrdenesFrecuente) {
        this.porcentajeRango = porcentajeRango;
        this.porcentajeAleatorio = porcentajeAleatorio;
        this.porcentajeFrecuente = porcentajeFrecuente;
        this.minimoOrdenesFrecuente = minimoOrdenesFrecuente;
    }

    /** ¿La fecha está dentro del rango? (los extremos cuentan) */
    public boolean estaEnRango(LocalDateTime fecha, LocalDateTime inicio, LocalDateTime fin) {
        return !fecha.isBefore(inicio) && !fecha.isAfter(fin);
    }

    /** Cliente frecuente = tiene al menos N órdenes previas */
    public boolean esClienteFrecuente(long ordenesPrevias) {
        return ordenesPrevias >= minimoOrdenesFrecuente;
    }

    /** Porcentaje total según las reglas */
    public BigDecimal calcularPorcentaje(boolean enRango, boolean aleatoria, boolean clienteFrecuente) {
        if (!enRango) {
            return BigDecimal.ZERO;                                        // fuera del rango: sin descuentos
        }
        BigDecimal porcentaje = aleatoria ? porcentajeAleatorio : porcentajeRango;   // 50 % o 10 %
        if (clienteFrecuente) {
            porcentaje = porcentaje.add(porcentajeFrecuente);              // +5 %
        }
        return porcentaje;
    }

    /** Valor en dinero: subtotal × porcentaje / 100, redondeado a 2 decimales */
    public BigDecimal calcularValorDescuento(BigDecimal subtotal, BigDecimal porcentaje) {
        return subtotal.multiply(porcentaje).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}