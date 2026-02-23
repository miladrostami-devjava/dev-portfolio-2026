package com.portfolio.exceptions.exception;

public class ProfileUpdateFailedException extends RuntimeException {
    // For profile update problems
    public ProfileUpdateFailedException(String message) {
        super(message);
    }

}
