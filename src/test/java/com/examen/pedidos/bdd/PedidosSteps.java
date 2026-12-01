package com.examen.pedidos.bdd;

import com.examen.pedidos.CalculadoraDescuento;
import com.examen.pedidos.RepositorioInventarioMemoria;
import com.examen.pedidos.ServicioPedido;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Definicion de pasos BDD conectados al servicio real de pedidos.
 */
public class PedidosSteps {

    private RepositorioInventarioMemoria repositorio;
    private ServicioPedido servicioPedido;
    private ServicioPedido.ResumenPedido resumenActual;
    private Exception excepcionCapturada;

    @Before
    public void prepararEscenario() {
        repositorio = new RepositorioInventarioMemoria();
        servicioPedido = new ServicioPedido(repositorio, new CalculadoraDescuento());
        resumenActual = null;
        excepcionCapturada = null;
    }

    @Dado("el producto {string} con stock de {int} unidades")
    public void configurarStock(String productoId, int stock) {
        repositorio.registrarStock(productoId, stock);
    }

    @Cuando("solicito {int} unidades de {string} a precio {int} con {int}% de descuento")
    public void solicitarPedido(int cantidad, String productoId, int precio, int descuento) {
        try {
            resumenActual = servicioPedido.procesarPedido(productoId, cantidad, precio, descuento);
        } catch (Exception e) {
            excepcionCapturada = e;
        }
    }

    @Entonces("el total final es {int} y el envio gratis es {string}")
    public void validarPedidoExitoso(int totalEsperado, String envioGratis) {
        assertNull(excepcionCapturada, "No se esperaba error al procesar el pedido");
        assertNotNull(resumenActual);
        assertEquals(totalEsperado, resumenActual.totalFinal(), 0.001);
        assertEquals("si".equalsIgnoreCase(envioGratis), resumenActual.envioGratis());
    }

    @Entonces("el pedido es rechazado por falta de stock")
    public void validarRechazoPorStock() {
        assertNull(resumenActual);
        assertInstanceOf(IllegalStateException.class, excepcionCapturada);
    }
}