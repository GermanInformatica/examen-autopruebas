package com.examen.pedidos;

/**
 * Contrato para consultar y actualizar el stock de productos.
 */
public interface RepositorioInventario {
    boolean hayStock(String productoId, int cantidad);
    void descontarStock(String productoId, int cantidad);
}