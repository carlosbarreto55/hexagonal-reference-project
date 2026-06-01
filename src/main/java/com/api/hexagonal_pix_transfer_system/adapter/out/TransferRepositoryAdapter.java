package com.api.hexagonal_pix_transfer_system.adapter.out;

import com.api.hexagonal_pix_transfer_system.adapter.out.entity.TransferJpaEntity;
import com.api.hexagonal_pix_transfer_system.adapter.out.repository.TransferJpaRepository;
import com.api.hexagonal_pix_transfer_system.application.domain.Transfer;
import com.api.hexagonal_pix_transfer_system.application.domain.Account;
import com.api.hexagonal_pix_transfer_system.application.port.out.TransferRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class TransferRepositoryAdapter implements TransferRepositoryPort {

    private final TransferJpaRepository jpaRepository;
    private final AccountRepositoryAdapter accountAdapter;

    public TransferRepositoryAdapter(TransferJpaRepository jpaRepository,
                                     AccountRepositoryAdapter accountAdapter) {
        this.jpaRepository = jpaRepository;
        this.accountAdapter = accountAdapter;
    }

    @Override
    public Transfer save(Transfer transfer) {
        TransferJpaEntity entity = new TransferJpaEntity(
                transfer.getId(),
                transfer.getPayer().getId(),
                transfer.getReceiver().getId(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getCreatedAt()
        );
        TransferJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Transfer> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    private Transfer toDomain(TransferJpaEntity entity) {
        Account payer = accountAdapter.findById(entity.getPayerAccountId()).orElse(null);
        Account receiver = accountAdapter.findById(entity.getReceiverAccountId()).orElse(null);

        return Transfer.builder()
                .id(entity.getId())
                .payer(payer)
                .receiver(receiver)
                .amount(entity.getAmount())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
