package com.api.hexagonal_pix_transfer_system.adapter.out;

import com.api.hexagonal_pix_transfer_system.adapter.out.entity.AccountJpaEntity;
import com.api.hexagonal_pix_transfer_system.adapter.out.repository.AccountJpaRepository;
import com.api.hexagonal_pix_transfer_system.application.domain.Account;
import com.api.hexagonal_pix_transfer_system.application.port.out.IAccountRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AccountRepositoryAdapter implements IAccountRepositoryPort {

    private final AccountJpaRepository jpaRepository;

    public AccountRepositoryAdapter(AccountJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Account> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Account> findByPixKey(String pixKey) {
        return jpaRepository.findByPixKey(pixKey).map(this::toDomain);
    }

    @Override
    public Account save(Account account) {
        AccountJpaEntity entity = toEntity(account);
        AccountJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    private Account toDomain(AccountJpaEntity entity) {
        return Account.builder()
                .id(entity.getId())
                .agency(entity.getAgency())
                .accountNumber(entity.getAccountNumber())
                .holderName(entity.getHolderName())
                .balance(entity.getBalance())
                .pixKey(entity.getPixKey())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private AccountJpaEntity toEntity(Account domain) {
        return new AccountJpaEntity(
                domain.getId(),
                domain.getAgency(),
                domain.getAccountNumber(),
                domain.getHolderName(),
                domain.getBalance(),
                domain.getPixKey(),
                domain.getCreatedAt()
        );
    }
}
