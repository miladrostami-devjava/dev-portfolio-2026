package com.portfolio.exceptions.exception;

public class InvalidCredentialsException extends RuntimeException {
    // For failed login
    public InvalidCredentialsException(String message) {
        super(message);
    }

}
