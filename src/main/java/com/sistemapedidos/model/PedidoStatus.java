package com.sistemapedidos.model;

/**
 * Enum que representa o status de um pedido.
 */
public enum PedidoStatus {
    CRIADO,
    PAGO,
    ENVIADO,
    ENTREGUE;

    public static PedidoStatus fromString(String value) {
        if (value == null) {
            return CRIADO;
        }
        try {
            return PedidoStatus.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Status de pedido inválido: " + value, ex);
        }
    }
}
