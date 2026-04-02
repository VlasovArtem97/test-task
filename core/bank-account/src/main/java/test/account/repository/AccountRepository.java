package test.account.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import test.account.model.Wallet;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findById(UUID uuid);
}
