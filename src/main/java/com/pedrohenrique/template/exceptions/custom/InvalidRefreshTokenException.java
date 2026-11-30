package com.pedrohenrique.template.exceptions.custom;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String message) {
        super("Token invalid");
    }
}
