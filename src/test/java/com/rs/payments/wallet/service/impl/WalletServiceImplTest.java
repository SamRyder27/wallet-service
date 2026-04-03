package com.rs.payments.wallet.service.impl;


import com.rs.payments.wallet.dto.BalanceResponse;
  // import com.rs.payments.wallet.dto.TransferResponse;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private WalletServiceImpl walletService;

    private UUID userId;
    private UUID walletId;
    private User user;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        walletId = UUID.randomUUID();
        user = new User();
        user.setId(userId);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("100.00"));
    }

    @Nested
    @DisplayName("createWalletForUser")
    class CreateWalletTests {
        @Test
        @DisplayName("Should create wallet for existing user")
        void shouldCreateWalletForExistingUser() {
            // Given
            UUID userId = UUID.randomUUID();
            User user = new User();
            user.setId(userId);

            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            // The service saves the user, which cascades to wallet.
            // We mock save to return the user.
            when(userRepository.save(user)).thenReturn(user);

            // When
            Wallet result = walletService.createWalletForUser(userId);

            // Then
            assertNotNull(result);
            assertEquals(BigDecimal.ZERO, result.getBalance());
            assertEquals(walletService.createWalletForUser(userId).getBalance(), BigDecimal.ZERO);

            // Verify interactions
            verify(userRepository, times(2)).findById(userId); // Called twice due to second assert
            verify(userRepository, times(2)).save(user);
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            // Given
            UUID userId = UUID.randomUUID();
            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            // When & Then
            assertThrows(ResourceNotFoundException.class, () -> walletService.createWalletForUser(userId));
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw WalletAlreadyExistsException when user already has a wallet")
        void shouldThrowWhenWalletAlreadyExists() {
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(walletRepository.existsByUserId(userId)).thenReturn(true);

            assertThrows(WalletAlreadyExistsException.class, () -> walletService.createWalletForUser(userId));
            verify(walletRepository, never()).save(any());
        }
    }

    // ── deposit ───────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("deposit")
    class DepositTests {

        @Test
        @DisplayName("Should increase balance and create DEPOSIT transaction")
        void shouldDepositAndCreateTransaction() {
            when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
            when(walletRepository.save(wallet)).thenReturn(wallet);
            when(transactionRepository.save(any())).thenReturn(new Transaction());

            Wallet result = walletService.deposit(walletId, new BigDecimal("50.00"));

            assertEquals(new BigDecimal("150.00"), result.getBalance());
            ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository).save(captor.capture());
            assertEquals(TransactionType.DEPOSIT, captor.getValue().getType());
            assertEquals(new BigDecimal("50.00"), captor.getValue().getAmount());
        }

        @Test
        @DisplayName("Should throw when wallet not found")
        void shouldThrowWhenWalletNotFound() {
            when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> walletService.deposit(walletId, new BigDecimal("50.00")));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException for zero amount")
        void shouldThrowForZeroAmount() {
            assertThrows(IllegalArgumentException.class,
                    () -> walletService.deposit(walletId, BigDecimal.ZERO));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException for negative amount")
        void shouldThrowForNegativeAmount() {
            assertThrows(IllegalArgumentException.class,
                    () -> walletService.deposit(walletId, new BigDecimal("-1.00")));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException for null amount")
        void shouldThrowForNullAmount() {
            assertThrows(IllegalArgumentException.class,
                    () -> walletService.deposit(walletId, null));
        }
    }

    // ── withdraw ──────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("withdraw")
    class WithdrawTests {

        @Test
        @DisplayName("Should decrease balance and create WITHDRAWAL transaction")
        void shouldWithdrawAndCreateTransaction() {
            when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
            when(walletRepository.save(wallet)).thenReturn(wallet);
            when(transactionRepository.save(any())).thenReturn(new Transaction());

            Wallet result = walletService.withdraw(walletId, new BigDecimal("40.00"));

            assertEquals(new BigDecimal("60.00"), result.getBalance());
            ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository).save(captor.capture());
            assertEquals(TransactionType.WITHDRAWAL, captor.getValue().getType());
        }

        @Test
        @DisplayName("Should throw InsufficientFundsException when balance too low")
        void shouldThrowOnInsufficientFunds() {
            when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

            assertThrows(InsufficientFundsException.class,
                    () -> walletService.withdraw(walletId, new BigDecimal("200.00")));
            verify(walletRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should allow withdrawing exact balance")
        void shouldAllowWithdrawingExactBalance() {
            when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
            when(walletRepository.save(wallet)).thenReturn(wallet);
            when(transactionRepository.save(any())).thenReturn(new Transaction());

            Wallet result = walletService.withdraw(walletId, new BigDecimal("100.00"));


            assertEquals(0, result.getBalance().compareTo(BigDecimal.ZERO),
                    "Balance should be zero after withdrawing full amount");
        }

        @Test
        @DisplayName("Balance should never go negative")
        void balanceShouldNeverGoNegative() {
            when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

            assertThrows(InsufficientFundsException.class,
                    () -> walletService.withdraw(walletId, new BigDecimal("100.01")));
            assertTrue(wallet.getBalance().compareTo(BigDecimal.ZERO) >= 0);
        }

        @Test
        @DisplayName("Should throw for zero amount")
        void shouldThrowForZeroAmount() {
            assertThrows(IllegalArgumentException.class,
                    () -> walletService.withdraw(walletId, BigDecimal.ZERO));
        }

        @Test
        @DisplayName("Should throw for null amount")
        void shouldThrowForNullAmount() {
            assertThrows(IllegalArgumentException.class,
                    () -> walletService.withdraw(walletId, null));
        }
    }

}
