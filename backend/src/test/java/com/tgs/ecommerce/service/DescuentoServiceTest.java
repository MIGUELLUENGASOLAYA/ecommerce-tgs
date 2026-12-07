package com.tgs.ecommerce.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class DescuentoServiceTest {

    // Sin Spring y sin mocks: la lógica es pura, se crea con new (10 %, 50 %, 5 %, mínimo 3 órdenes)
    private final DescuentoService service = new DescuentoService(
            new BigDecimal("10"), new BigDecimal("50"), new BigDecimal("5"), 3);

    private final LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 0, 0);
    private final LocalDateTime fin = LocalDateTime.of(2026, 12, 31, 23, 59);

    // ---------- La tabla de reglas: una fila = un caso ----------
    @ParameterizedTest(name = "enRango={0}, aleatoria={1}, frecuente={2} → {3} %")
    @CsvSource({
            // enRango, aleatoria, frecuente, esperado
            "false, false, false, 0",
            "false, true,  true,  0",     // fuera del rango: NINGÚN descuento
            "true,  false, false, 10",    // solo rango
            "true,  false, true,  15",    // rango + cliente frecuente
            "true,  true,  false, 50",    // pedido aleatorio (reemplaza el 10)
            "true,  true,  true,  55"     // aleatorio + cliente frecuente
    })
    @DisplayName("Porcentaje de descuento según las reglas")
    void calcularPorcentaje(boolean enRango, boolean aleatoria, boolean frecuente, String esperado) {
        BigDecimal resultado = service.calcularPorcentaje(enRango, aleatoria, frecuente);
        assertThat(resultado).isEqualByComparingTo(esperado);
    }

    // ---------- Rango de fechas ----------
    @Test
    @DisplayName("Una fecha dentro del rango aplica")
    void fechaDentroDelRango() {
        assertThat(service.estaEnRango(LocalDateTime.of(2026, 12, 15, 10, 0), inicio, fin)).isTrue();
    }

    @Test
    @DisplayName("Fechas antes o después del rango no aplican")
    void fechaFueraDelRango() {
        assertThat(service.estaEnRango(LocalDateTime.of(2026, 11, 30, 23, 59), inicio, fin)).isFalse();
        assertThat(service.estaEnRango(LocalDateTime.of(2027, 1, 1, 0, 0), inicio, fin)).isFalse();
    }

    @Test
    @DisplayName("Los extremos del rango (inicio y fin exactos) sí aplican")
    void extremosDelRango() {
        assertThat(service.estaEnRango(inicio, inicio, fin)).isTrue();
        assertThat(service.estaEnRango(fin, inicio, fin)).isTrue();
    }

    // ---------- Cliente frecuente ----------
    @Test
    @DisplayName("Cliente frecuente a partir de 3 órdenes previas")
    void clienteFrecuente() {
        assertThat(service.esClienteFrecuente(2)).isFalse();
        assertThat(service.esClienteFrecuente(3)).isTrue();
        assertThat(service.esClienteFrecuente(10)).isTrue();
    }

    // ---------- Valor en dinero ----------
    @Test
    @DisplayName("Valor del descuento: 15 % de 100.000 = 15.000")
    void valorDescuento() {
        BigDecimal valor = service.calcularValorDescuento(new BigDecimal("100000"), new BigDecimal("15"));
        assertThat(valor).isEqualByComparingTo("15000.00");
    }

    @Test
    @DisplayName("Redondeo a 2 decimales: 10 % de 333,33 = 33,33")
    void redondeo() {
        BigDecimal valor = service.calcularValorDescuento(new BigDecimal("333.33"), new BigDecimal("10"));
        assertThat(valor).isEqualByComparingTo("33.33");
    }

    // ---------- Parametrizable ----------
    @Test
    @DisplayName("Si cambia la configuración (20 %), el cálculo cambia sin tocar código")
    void configuracionDiferente() {
        DescuentoService otro = new DescuentoService(
                new BigDecimal("20"), new BigDecimal("50"), new BigDecimal("5"), 3);
        assertThat(otro.calcularPorcentaje(true, false, false)).isEqualByComparingTo("20");
    }
}