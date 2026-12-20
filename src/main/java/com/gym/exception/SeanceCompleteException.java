package com.gym.exception;

public class SeanceCompleteException extends RuntimeException {
    public SeanceCompleteException(String message) {
        super(message);
    }
}