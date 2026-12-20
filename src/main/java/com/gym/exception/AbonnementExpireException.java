package com.gym.exception;

public class AbonnementExpireException extends RuntimeException {
    public AbonnementExpireException(String message) {
        super(message);
    }
}