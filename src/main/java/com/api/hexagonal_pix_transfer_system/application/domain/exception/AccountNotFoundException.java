package com.api.hexagonal_pix_transfer_system.application.domain.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String pixKey) {
        super("Account not found for pix key: " + pixKey);
    }

    public AccountNotFoundException(Long id) {
        super("Account not found for id: " + id);
    }
}
