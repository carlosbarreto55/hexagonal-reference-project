package com.api.hexagonal_pix_transfer_system.application.port.in;

import com.api.hexagonal_pix_transfer_system.application.domain.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Builder
public class TransferResponseDto {
    private Long transferId;
    private String payerName;
    private String receiverName;
    private BigDecimal amount;
    private PaymentStatus status;
    private Instant createdAt;
}
