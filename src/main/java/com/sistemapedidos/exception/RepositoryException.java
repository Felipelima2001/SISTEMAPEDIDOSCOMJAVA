package com.sistemapedidos.exception;

/**
 * Exceção de runtime usada para erros na camada de acesso a dados.
 */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }

    public RepositoryException(String message) {
        super(message);
    }
}
