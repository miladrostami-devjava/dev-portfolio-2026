package com.portfolio.exceptions.exception;

public class DuplicateUserException extends RuntimeException {
    // For unique constraints on User (username/email)
    public DuplicateUserException(String message) {
        super(message);
    }

}
