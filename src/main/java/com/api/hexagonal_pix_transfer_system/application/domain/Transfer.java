package com.api.hexagonal_pix_transfer_system.application.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class Transfer {
    private Long id;
    private Account payer;
    private Account receiver;
    private BigDecimal amount;
    private PaymentStatus status;
    private Instant createdAt;

    public void complete() {
        this.status = PaymentStatus.COMPLETED;
    }

    public void fail() {
        this.status = PaymentStatus.FAILED;
    }

    public void reject() {
        this.status = PaymentStatus.REJECTED;
    }
}
