package com.examen.pedidos;

/**
 * Coordina la validacion de inventario y el calculo final de un pedido.
 */
public class ServicioPedido {

    private final RepositorioInventario inventario;
    private final CalculadoraDescuento calculadora;

    public ServicioPedido(RepositorioInventario inventario, CalculadoraDescuento calculadora) {
        this.inventario = inventario;
        this.calculadora = calculadora;
    }

    public record ResumenPedido(String productoId, int cantidad, double totalFinal, boolean envioGratis) {}

    public ResumenPedido procesarPedido(String productoId, int cantidad, double precioUnitario, double porcentajeDescuento) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        if (!inventario.hayStock(productoId, cantidad)) {
            throw new IllegalStateException("No hay stock suficiente para el producto: " + productoId);
        }

        double montoBruto = precioUnitario * cantidad;
        double totalFinal = calculadora.calcularTotal(montoBruto, porcentajeDescuento);
        boolean envioGratis = calculadora.esEnvioGratis(totalFinal);

        inventario.descontarStock(productoId, cantidad);
        return new ResumenPedido(productoId, cantidad, totalFinal, envioGratis);
    }
}