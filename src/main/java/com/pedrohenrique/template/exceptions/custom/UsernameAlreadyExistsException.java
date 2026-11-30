package com.pedrohenrique.template.exceptions.custom;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException() {
        super("The username is in use");
    }
}
