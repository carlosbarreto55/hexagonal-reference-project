package com.api.hexagonal_pix_transfer_system.application.port.out;

import com.api.hexagonal_pix_transfer_system.application.domain.Transfer;

import java.util.Optional;

public interface TransferRepositoryPort {
    Transfer save(Transfer transfer);

    Optional<Transfer> findById(Long id);
}
