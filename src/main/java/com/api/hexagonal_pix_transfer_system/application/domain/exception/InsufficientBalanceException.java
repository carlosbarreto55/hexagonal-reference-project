package com.api.hexagonal_pix_transfer_system.application.domain.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(Long accountId, BigDecimal amount) {
        super("Account " + accountId + " has insufficient balance for transfer of " + amount);
    }
}
