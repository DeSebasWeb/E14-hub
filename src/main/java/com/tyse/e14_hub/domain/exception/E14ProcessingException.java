package com.tyse.e14_hub.domain.exception;

public class E14ProcessingException extends RuntimeException {

    public E14ProcessingException(String message) {
        super(message);
    }

    public E14ProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
