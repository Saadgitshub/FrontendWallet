package com.example.wallet.wallet;

import com.example.wallet.transaction.Transaction;
import com.example.wallet.transaction.TransactionRepository;
import com.example.wallet.transaction.TransactionType;
import com.example.wallet.common.BlockchainService;
import com.example.wallet.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final BlockchainService blockchainService;

    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository, BlockchainService blockchainService) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.blockchainService = blockchainService;
    }

    public List<Wallet> listUserWallets(User owner) {
        return walletRepository.findByOwner(owner);
    }

    @Transactional
    public Wallet createWallet(User owner, Currency currency) {
        return walletRepository.findByOwnerAndCurrency(owner, currency)
            .orElseGet(() -> {
                Wallet w = new Wallet();
                w.setOwner(owner);
                w.setCurrency(currency);
                w.setBalance(BigDecimal.ZERO);
                return walletRepository.save(w);
            });
    }

    @Transactional
    public Transaction send(User fromOwner, Currency currency, BigDecimal amount, Long toWalletId) {
        Wallet from = walletRepository.findByOwnerAndCurrency(fromOwner, currency)
            .orElseThrow(() -> new IllegalArgumentException("Sender wallet not found"));
        Wallet to = walletRepository.findById(toWalletId)
            .orElseThrow(() -> new IllegalArgumentException("Recipient wallet not found"));
        if (!to.getCurrency().equals(currency)) {
            throw new IllegalArgumentException("Currency mismatch between sender and recipient wallet");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        walletRepository.save(from);
        walletRepository.save(to);

        Transaction tx = new Transaction();
        tx.setFromWallet(from);
        tx.setToWallet(to);
        tx.setAmount(amount);
        tx.setCurrency(currency);
        tx.setType(TransactionType.SEND);
        String hash = blockchainService.computeHash(tx);
        tx.setBlockchainHash(hash);
        return transactionRepository.save(tx);
    }

    public List<Transaction> history(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
            .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
        return transactionRepository.findByFromWalletOrToWalletOrderByCreatedAtDesc(wallet, wallet);
    }
}
