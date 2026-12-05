package com.perfumeadvisor.auth.exception;

/**
 * Thrown when login credentials (email or password) are invalid.
 * Uses a generic message to avoid revealing which field was wrong.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
