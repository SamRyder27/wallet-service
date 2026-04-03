package com.rs.payments.wallet.service;

import com.rs.payments.wallet.dto.BalanceResponse;
import com.rs.payments.wallet.dto.TransferResponse;
import com.rs.payments.wallet.model.Wallet;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletService {
    Wallet createWalletForUser(UUID userId);

    Wallet deposit(UUID walletId, BigDecimal amount);

    Wallet withdraw(UUID walletId, BigDecimal amount);

    BalanceResponse getBalance(UUID walletId);

    TransferResponse transfer(UUID fromWalletId, UUID toWalletId, BigDecimal amount);


}