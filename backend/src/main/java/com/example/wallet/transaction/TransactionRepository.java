package com.example.wallet.transaction;

import com.example.wallet.wallet.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByFromWalletOrToWalletOrderByCreatedAtDesc(Wallet from, Wallet to);
}
