package com.example.wallet.wallet;

import java.math.BigDecimal;

public record WalletDto(Long id, String currency, BigDecimal balance) {
    public static WalletDto from(Wallet w) {
        return new WalletDto(w.getId(), w.getCurrency().name(), w.getBalance());
    }
}
