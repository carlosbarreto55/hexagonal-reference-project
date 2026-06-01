package com.api.hexagonal_pix_transfer_system.adapter.out.repository;

import com.api.hexagonal_pix_transfer_system.adapter.out.entity.TransferJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferJpaRepository extends JpaRepository<TransferJpaEntity, Long> {
}
