package com.examen.pedidos;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias aisladas para ServicioPedido usando Mockito.
 */
class ServicioPedidoTest {

    private RepositorioInventario inventarioMock;
    private CalculadoraDescuento calculadoraMock;
    private ServicioPedido servicioPedido;

    @BeforeEach
    void configurarEscenario() {
        inventarioMock = mock(RepositorioInventario.class);
        calculadoraMock = mock(CalculadoraDescuento.class);
        servicioPedido = new ServicioPedido(inventarioMock, calculadoraMock);
    }

    @Test
    @DisplayName("Debe procesar el pedido y descontar stock cuando hay disponibilidad")
    void debeProcesarPedidoCuandoHayStock() {
        when(inventarioMock.hayStock("PROD-01", 2)).thenReturn(true);
        when(calculadoraMock.calcularTotal(60000.0, 10.0)).thenReturn(54000.0);
        when(calculadoraMock.esEnvioGratis(54000.0)).thenReturn(true);

        ServicioPedido.ResumenPedido resumen =
                servicioPedido.procesarPedido("PROD-01", 2, 30000.0, 10.0);

        assertEquals("PROD-01", resumen.productoId());
        assertEquals(2, resumen.cantidad());
        assertEquals(54000.0, resumen.totalFinal(), 0.001);
        assertTrue(resumen.envioGratis());
        verify(inventarioMock).descontarStock("PROD-01", 2);
    }

    @Test
    @DisplayName("Debe lanzar excepcion y no descontar stock si falta inventario")
    void debeFallarCuandoNoHayStockSuficiente() {
        when(inventarioMock.hayStock("PROD-02", 5)).thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> servicioPedido.procesarPedido("PROD-02", 5, 15000.0, 0.0));

        verify(inventarioMock, never()).descontarStock(anyString(), anyInt());
        verifyNoInteractions(calculadoraMock);
    }

    @Test
    @DisplayName("Debe rechazar pedidos con cantidad menor o igual a cero")
    void debeRechazarCantidadInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> servicioPedido.procesarPedido("PROD-03", 0, 10000.0, 5.0));

        verifyNoInteractions(inventarioMock, calculadoraMock);
    }
}