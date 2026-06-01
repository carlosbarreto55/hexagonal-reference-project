package com.api.hexagonal_pix_transfer_system.application.service;

import com.api.hexagonal_pix_transfer_system.application.domain.Account;
import com.api.hexagonal_pix_transfer_system.application.domain.PaymentStatus;
import com.api.hexagonal_pix_transfer_system.application.domain.Transfer;
import com.api.hexagonal_pix_transfer_system.application.domain.exception.AccountNotFoundException;
import com.api.hexagonal_pix_transfer_system.application.domain.exception.InsufficientBalanceException;
import com.api.hexagonal_pix_transfer_system.application.domain.exception.TransferValidationException;
import com.api.hexagonal_pix_transfer_system.application.port.in.IPixTransferUseCase;
import com.api.hexagonal_pix_transfer_system.application.port.in.TransferRequestDto;
import com.api.hexagonal_pix_transfer_system.application.port.out.IAccountRepositoryPort;
import com.api.hexagonal_pix_transfer_system.application.port.out.TransferRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class PixTransferUseCase implements IPixTransferUseCase {

    private final IAccountRepositoryPort accountRepository;
    private final TransferRepositoryPort transferRepository;

    public PixTransferUseCase(IAccountRepositoryPort accountRepository,
                              TransferRepositoryPort transferRepository) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    @Override
    @Transactional
    public Transfer execute(TransferRequestDto request) {
        if (request.getPayerPixKey().equals(request.getReceiverPixKey())) {
            throw new TransferValidationException("Payer and receiver must be different");
        }

        Account payer = accountRepository.findByPixKey(request.getPayerPixKey())
                .orElseThrow(() -> new AccountNotFoundException(request.getPayerPixKey()));

        Account receiver = accountRepository.findByPixKey(request.getReceiverPixKey())
                .orElseThrow(() -> new AccountNotFoundException(request.getReceiverPixKey()));

        BigDecimal amount = request.getAmount();

        if (!payer.hasSufficientBalance(amount)) {
            Transfer failedTransfer = Transfer.builder()
                    .payer(payer)
                    .receiver(receiver)
                    .amount(amount)
                    .status(PaymentStatus.FAILED)
                    .createdAt(Instant.now())
                    .build();
            return transferRepository.save(failedTransfer);
        }

        payer.debit(amount);
        receiver.credit(amount);

        accountRepository.save(payer);
        accountRepository.save(receiver);

        Transfer transfer = Transfer.builder()
                .payer(payer)
                .receiver(receiver)
                .amount(amount)
                .status(PaymentStatus.COMPLETED)
                .createdAt(Instant.now())
                .build();

        return transferRepository.save(transfer);
    }
}
