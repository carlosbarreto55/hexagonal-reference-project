package com.api.hexagonal_pix_transfer_system.adapter.out;

import com.api.hexagonal_pix_transfer_system.adapter.out.entity.AccountJpaEntity;
import com.api.hexagonal_pix_transfer_system.adapter.out.repository.AccountJpaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class DataSeeder implements ApplicationRunner {

    private final AccountJpaRepository accountJpaRepository;

    public DataSeeder(AccountJpaRepository accountJpaRepository) {
        this.accountJpaRepository = accountJpaRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (accountJpaRepository.count() > 0) {
            return;
        }

        accountJpaRepository.save(new AccountJpaEntity(
                null, "0001", "123456-7", "Alice Silva",
                new BigDecimal("5000.00"), "alice@pix.com", Instant.now()
        ));
        accountJpaRepository.save(new AccountJpaEntity(
                null, "0001", "765432-1", "Bruno Costa",
                new BigDecimal("2000.00"), "bruno@pix.com", Instant.now()
        ));
        accountJpaRepository.save(new AccountJpaEntity(
                null, "0002", "111222-3", "Carla Souza",
                new BigDecimal("0.00"), "carla@pix.com", Instant.now()
        ));
    }
}
