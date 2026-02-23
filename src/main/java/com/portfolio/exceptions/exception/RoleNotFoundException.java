package com.portfolio.exceptions.exception;

public class RoleNotFoundException extends RuntimeException {
    // If the roles have problems
    public RoleNotFoundException(String message) {
        super(message);
    }

}
