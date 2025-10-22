package com.example.wallet.common;

import com.example.wallet.transaction.Transaction;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class BlockchainService {

    public String computeHash(Transaction tx) {
        String data = String.join("|",
            String.valueOf(tx.getFromWallet().getId()),
            String.valueOf(tx.getToWallet().getId()),
            tx.getAmount().toPlainString(),
            String.valueOf(tx.getCreatedAt().toEpochSecond())
        );
        return sha256Hex(data);
    }

    public boolean verify(Transaction tx) {
        return computeHash(tx).equals(tx.getBlockchainHash());
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
