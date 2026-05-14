package com.microinvest.api.service;

public class DuplicateEmailException extends RuntimeException {

    private final String email;

    public DuplicateEmailException(String email) {
        super("Email already registered");
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
