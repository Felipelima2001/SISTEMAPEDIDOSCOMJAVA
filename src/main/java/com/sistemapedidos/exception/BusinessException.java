package com.sistemapedidos.exception;

/**
 * Exceção usada para regras de negócio e validação da camada service.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
