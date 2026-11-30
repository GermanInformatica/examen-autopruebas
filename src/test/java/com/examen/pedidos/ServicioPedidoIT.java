package com.examen.pedidos;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas de integracion entre ServicioPedido, CalculadoraDescuento y RepositorioInventarioMemoria.
 */
class ServicioPedidoIT {

    private RepositorioInventarioMemoria repositorio;
    private ServicioPedido servicioPedido;

    @BeforeEach
    void prepararEntornoLimpio() {
        repositorio = new RepositorioInventarioMemoria();
        repositorio.registrarStock("LAPTOP-01", 5);
        repositorio.registrarStock("MOUSE-02", 10);
        servicioPedido = new ServicioPedido(repositorio, new CalculadoraDescuento());
    }

    @ParameterizedTest(name = "Cantidad {0} x {1} con {2}% desc. -> total {3}, envioGratis={4}")
    @CsvSource({
            "2, 30000.0, 10.0, 54000.0, true",
            "1, 20000.0, 15.0, 17000.0, false"
    })
    @DisplayName("Debe integrar calculo de descuento, envio gratis y descuento real de stock")
    void debeIntegrarCalculoYActualizacionDeStock(
            int cantidad, double precioUnitario, double descuento,
            double totalEsperado, boolean envioGratisEsperado) {

        ServicioPedido.ResumenPedido resumen =
                servicioPedido.procesarPedido("MOUSE-02", cantidad, precioUnitario, descuento);

        assertEquals(totalEsperado, resumen.totalFinal(), 0.001);
        assertEquals(envioGratisEsperado, resumen.envioGratis());
        assertEquals(10 - cantidad, repositorio.consultarStock("MOUSE-02"));
    }

    @Test
    @DisplayName("Debe bloquear un segundo pedido cuando el stock acumulado se agota")
    void debeBloquearPedidoCuandoSeAgotaElStockEnPedidosConsecutivos() {
        servicioPedido.procesarPedido("LAPTOP-01", 4, 250000.0, 5.0);
        assertEquals(1, repositorio.consultarStock("LAPTOP-01"));

        assertThrows(IllegalStateException.class,
                () -> servicioPedido.procesarPedido("LAPTOP-01", 2, 250000.0, 5.0));

        assertEquals(1, repositorio.consultarStock("LAPTOP-01"));
    }
}