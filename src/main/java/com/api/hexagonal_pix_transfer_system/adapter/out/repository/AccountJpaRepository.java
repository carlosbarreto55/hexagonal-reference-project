package com.api.hexagonal_pix_transfer_system.adapter.out.repository;

import com.api.hexagonal_pix_transfer_system.adapter.out.entity.AccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountJpaRepository extends JpaRepository<AccountJpaEntity, Long> {
    Optional<AccountJpaEntity> findByPixKey(String pixKey);
}
