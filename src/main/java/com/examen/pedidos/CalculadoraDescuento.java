package com.examen.pedidos;

/**
 * Gestiona el calculo de descuentos y reglas de envio para pedidos.
 */
public class CalculadoraDescuento {

    private static final double UMBRAL_ENVIO_GRATIS = 50000.0;

    /**
     * Calcula el monto final aplicando un porcentaje de descuento.
     *
     * @param monto               Monto bruto del pedido (no negativo).
     * @param porcentajeDescuento Porcentaje entre 0 y 100.
     * @return Monto neto luego del descuento.
     */
    public double calcularTotal(double monto, double porcentajeDescuento) {
        if (monto < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo");
        }
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
        return monto - (monto * (porcentajeDescuento / 100.0));
    }

    /**
     * Determina si el pedido califica para envio gratuito.
     *
     * @param totalFinal Monto final del pedido tras descuentos.
     * @return true si alcanza o supera el umbral de envio gratis.
     */
    public boolean esEnvioGratis(double totalFinal) {
        return totalFinal >= UMBRAL_ENVIO_GRATIS;
    }
}