package com.example.wallet.wallet;

import com.example.wallet.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    List<Wallet> findByOwner(User owner);
    Optional<Wallet> findByOwnerAndCurrency(User owner, Currency currency);
}
