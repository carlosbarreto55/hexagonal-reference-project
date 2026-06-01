package com.api.hexagonal_pix_transfer_system.application.domain.exception;

public class TransferValidationException extends RuntimeException {
    public TransferValidationException(String message) {
        super(message);
    }
}
