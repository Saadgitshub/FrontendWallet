package com.example.wallet.wallet;

import com.example.wallet.transaction.Transaction;
import com.example.wallet.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    public record CreateWalletRequest(@NotNull Currency currency) {}

    @PostMapping
    public WalletDto create(@AuthenticationPrincipal User user, @Valid @RequestBody CreateWalletRequest req) {
        return WalletDto.from(walletService.createWallet(user, req.currency()));
    }

    @GetMapping
    public List<WalletDto> list(@AuthenticationPrincipal User user) {
        return walletService.listUserWallets(user).stream().map(WalletDto::from).toList();
    }

    public record SendRequest(@NotNull Currency currency, @NotNull Long toWalletId, @NotNull BigDecimal amount) {}

    @PostMapping("/send")
    public Transaction send(@AuthenticationPrincipal User user, @Valid @RequestBody SendRequest req) {
        return walletService.send(user, req.currency(), req.amount(), req.toWalletId());
    }

    @GetMapping("/{walletId}/transactions")
    public List<Transaction> history(@AuthenticationPrincipal User user, @PathVariable Long walletId) {
        return walletService.history(walletId);
    }
}
