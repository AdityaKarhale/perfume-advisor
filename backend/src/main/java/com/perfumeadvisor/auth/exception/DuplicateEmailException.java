package com.perfumeadvisor.auth.exception;

/**
 * Thrown when attempting to register an account with an email that is already in use.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}
