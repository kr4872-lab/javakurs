package org.example.exception;

public class LocalizedNumberException extends Exception {

    public LocalizedNumberException(String message) {
        super(message);
    }

    public LocalizedNumberException(String message, Throwable cause) {
        super(message, cause);
    }
}