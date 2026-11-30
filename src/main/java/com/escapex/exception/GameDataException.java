package com.escapex.exception;

public class GameDataException extends RuntimeException {
    public GameDataException(String message, Throwable cause) {
        super(message, cause);
    }
}