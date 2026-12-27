package com.rs.payments.wallet.service.impl;

import com.rs.payments.wallet.dto.BalanceResponse;
import com.rs.payments.wallet.dto.TransferResponse;
import com.rs.payments.wallet.exception.InsufficientFundsException;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.exception.WalletAlreadyExistsException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.TransactionType;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.TransactionRepository;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.repository.WalletRepository;
import com.rs.payments.wallet.service.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class WalletServiceImpl implements WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletServiceImpl(UserRepository userRepository, WalletRepository walletRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public Wallet createWalletForUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (walletRepository.existsByUserId(userId)) {
            throw new WalletAlreadyExistsException("User already has a wallet.");
        }
        Wallet wallet = new Wallet();
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setUser(user);
        user.setWallet(wallet);


        user = userRepository.save(user); // Cascade saves wallet
        return user.getWallet();
    }

    @Override
    @Transactional
    public Wallet deposit(UUID walletId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than 0.");
        }
        Wallet wallet = findWalletById(walletId);
        wallet.setBalance(wallet.getBalance().add(amount));
        Wallet saved = walletRepository.save(wallet);
        recordTransaction(saved, amount, TransactionType.DEPOSIT, "Deposit");
        return saved;
    }

    @Override
    @Transactional
    public Wallet withdraw(UUID walletId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than 0.");
        }
        Wallet wallet = findWalletById(walletId);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds: available balance is " + wallet.getBalance());
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        Wallet saved = walletRepository.save(wallet);
        recordTransaction(saved, amount, TransactionType.WITHDRAWAL, "Withdrawal");
        return saved;

    }

    @Override
    @Transactional(readOnly = true)
    public BalanceResponse getBalance(UUID walletId) {
        Wallet wallet = findWalletById(walletId);
        return new BalanceResponse(wallet.getId(), wallet.getBalance());
    }

    @Override
    @Transactional
    public TransferResponse transfer(UUID fromWalletId, UUID toWalletId, BigDecimal amount)  {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than 0.");
        }
        if (fromWalletId.equals(toWalletId)) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet.");
        }
        Wallet fromWallet = findWalletById(fromWalletId);
        Wallet toWallet = findWalletById(toWalletId);
        if (fromWallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds: available balance is " + fromWallet.getBalance());
        }
        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        toWallet.setBalance(toWallet.getBalance().add(amount));
        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);
        LocalDateTime now = LocalDateTime.now();
        recordTransactionAt(fromWallet, amount, TransactionType.TRANSFER_OUT, "Transfer to wallet " + toWalletId, now);
        recordTransactionAt(toWallet, amount, TransactionType.TRANSFER_IN, "Transfer from wallet " + fromWalletId, now);
        return new TransferResponse(fromWalletId, toWalletId, amount, fromWallet.getBalance(), now);

    }

    /*
    Helper methods for working
     */
    private Wallet findWalletById(UUID walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));
    }

    private void recordTransaction(Wallet wallet, BigDecimal amount, TransactionType type, String description) {
        recordTransactionAt(wallet, amount, type, description, LocalDateTime.now());
    }

    private void recordTransactionAt(Wallet wallet, BigDecimal amount, TransactionType type,
                                     String description, LocalDateTime timestamp) {
        Transaction tx = new Transaction();
        tx.setWallet(wallet);
        tx.setAmount(amount);
        tx.setType(type);
        tx.setDescription(description);
        tx.setTimestamp(timestamp);
        transactionRepository.save(tx);
    }

}