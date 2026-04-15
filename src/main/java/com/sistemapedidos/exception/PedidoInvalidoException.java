package com.sistemapedidos.exception;

/**
 * Exceção específica para regras de negócio de pedidos inválidos.
 */
public class PedidoInvalidoException extends BusinessException {

    public PedidoInvalidoException(String message) {
        super(message);
    }

    public PedidoInvalidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
