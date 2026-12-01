package com.examen.pedidos;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementacion en memoria de RepositorioInventario para ejecucion e integracion.
 */
public class RepositorioInventarioMemoria implements RepositorioInventario {

    private final Map<String, Integer> stockPorProducto = new HashMap<>();

    public void registrarStock(String productoId, int cantidadInicial) {
        if (cantidadInicial < 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser negativo");
        }
        stockPorProducto.put(productoId, cantidadInicial);
    }

    public int consultarStock(String productoId) {
        return stockPorProducto.getOrDefault(productoId, 0);
    }

    @Override
    public boolean hayStock(String productoId, int cantidad) {
        return consultarStock(productoId) >= cantidad;
    }

    @Override
    public void descontarStock(String productoId, int cantidad) {
        int actual = consultarStock(productoId);
        if (actual < cantidad) {
            throw new IllegalStateException("Stock insuficiente para descontar el producto: " + productoId);
        }
        stockPorProducto.put(productoId, actual - cantidad);
    }
}