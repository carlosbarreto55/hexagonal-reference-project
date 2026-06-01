package com.api.hexagonal_pix_transfer_system.application.port.out;

import com.api.hexagonal_pix_transfer_system.application.domain.Account;

import java.util.Optional;

public interface IAccountRepositoryPort {
    Optional<Account> findById(Long id);

    Optional<Account> findByPixKey(String pixKey);

    Account save(Account account);
}
