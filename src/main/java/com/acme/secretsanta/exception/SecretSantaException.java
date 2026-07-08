package com.acme.secretsanta.exception;

public class SecretSantaException extends RuntimeException {

    public SecretSantaException(String message) {
        super(message);
    }

    public SecretSantaException(String message, Throwable cause) {
        super(message, cause);
    }
}
