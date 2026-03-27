package com.example.schoolmanagement.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A student with email already exists: " + email);
    }
}
