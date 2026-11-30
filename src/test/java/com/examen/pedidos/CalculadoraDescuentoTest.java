package com.examen.pedidos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para validar el calculo de descuentos y envio gratis.
 */
class CalculadoraDescuentoTest {

    private final CalculadoraDescuento calculadora = new CalculadoraDescuento();

    @Test
    @DisplayName("Debe aplicar correctamente un 20% de descuento")
    void debeAplicarDescuentoCorrectamente() {
        double resultado = calculadora.calcularTotal(10000.0, 20.0);
        assertEquals(8000.0, resultado, 0.001);
    }

    @Test
    @DisplayName("Debe lanzar excepcion si el descuento supera el 100%")
    void debeRechazarDescuentoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularTotal(10000.0, 120.0));
    }

    @Test
    @DisplayName("Debe habilitar envio gratis cuando el total es mayor o igual a 50000")
    void debeValidarEnvioGratis() {
        assertTrue(calculadora.esEnvioGratis(50000.0));
        assertFalse(calculadora.esEnvioGratis(49999.0));
    }
}