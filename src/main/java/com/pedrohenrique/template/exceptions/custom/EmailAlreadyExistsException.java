package com.pedrohenrique.template.exceptions.custom;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("The email is currently in use.");
    }
}