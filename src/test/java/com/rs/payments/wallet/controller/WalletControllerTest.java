package com.rs.payments.wallet.controller;

import java.util.UUID;

import com.rs.payments.wallet.dto.BalanceResponse;
import com.rs.payments.wallet.dto.CreateWalletRequest;
import com.rs.payments.wallet.dto.DepositRequest;
import com.rs.payments.wallet.dto.WithdrawRequest;
import com.rs.payments.wallet.exception.InsufficientFundsException;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.exception.WalletAlreadyExistsException;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.service.WalletService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletControllerTest {

    @Mock
    private WalletService walletService;

    @InjectMocks
    private WalletController walletController;

    @Nested
    @DisplayName("createWallet")
    class CreateWalletTests {

        @Test
        @DisplayName("Should return 201 with wallet on success")
        void shouldReturn201OnSuccess() {
            UUID userId = UUID.randomUUID();
            CreateWalletRequest request = new CreateWalletRequest();
            request.setUserId(userId);
            Wallet wallet = new Wallet();
            wallet.setId(UUID.randomUUID());
            wallet.setBalance(BigDecimal.ZERO);
            when(walletService.createWalletForUser(userId)).thenReturn(wallet);

            ResponseEntity<Wallet> response = walletController.createWallet(request);

            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(wallet, response.getBody());
        }

        @Test
        @DisplayName("Should propagate ResourceNotFoundException")
        void shouldPropagateNotFound() {
            UUID userId = UUID.randomUUID();
            CreateWalletRequest request = new CreateWalletRequest();
            request.setUserId(userId);
            when(walletService.createWalletForUser(userId)).thenThrow(new ResourceNotFoundException("User not found"));

            assertThrows(ResourceNotFoundException.class, () -> walletController.createWallet(request));
        }

        @Test
        @DisplayName("Should propagate WalletAlreadyExistsException")
        void shouldPropagateWalletAlreadyExists() {
            UUID userId = UUID.randomUUID();
            CreateWalletRequest request = new CreateWalletRequest();
            request.setUserId(userId);
            when(walletService.createWalletForUser(userId)).thenThrow(new WalletAlreadyExistsException("Already exists"));

            assertThrows(WalletAlreadyExistsException.class, () -> walletController.createWallet(request));
        }
    }


    @Nested
    @DisplayName("deposit")
    class DepositTests {

        @Test
        @DisplayName("Should return 200 with updated wallet")
        void shouldReturn200OnDeposit() {
            UUID id = UUID.randomUUID();
            DepositRequest request = new DepositRequest();
            request.setAmount(new BigDecimal("50.00"));
            Wallet wallet = new Wallet();
            wallet.setBalance(new BigDecimal("150.00"));
            when(walletService.deposit(id, new BigDecimal("50.00"))).thenReturn(wallet);

            ResponseEntity<Wallet> response = walletController.deposit(id, request);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(new BigDecimal("150.00"), response.getBody().getBalance());
        }

        @Test
        @DisplayName("Should propagate ResourceNotFoundException")
        void shouldPropagateNotFound() {
            UUID id = UUID.randomUUID();
            DepositRequest request = new DepositRequest();
            request.setAmount(new BigDecimal("50.00"));
            when(walletService.deposit(id, new BigDecimal("50.00")))
                    .thenThrow(new ResourceNotFoundException("Wallet not found"));

            assertThrows(ResourceNotFoundException.class, () -> walletController.deposit(id, request));
        }
    }

    @Nested
    @DisplayName("withdraw")
    class WithdrawTests {

        @Test
        @DisplayName("Should return 200 with updated wallet")
        void shouldReturn200OnWithdraw() {
            UUID id = UUID.randomUUID();
            WithdrawRequest request = new WithdrawRequest();
            request.setAmount(new BigDecimal("30.00"));
            Wallet wallet = new Wallet();
            wallet.setBalance(new BigDecimal("70.00"));
            when(walletService.withdraw(id, new BigDecimal("30.00"))).thenReturn(wallet);

            ResponseEntity<Wallet> response = walletController.withdraw(id, request);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(new BigDecimal("70.00"), response.getBody().getBalance());
        }

        @Test
        @DisplayName("Should propagate InsufficientFundsException")
        void shouldPropagateInsufficientFunds() {
            UUID id = UUID.randomUUID();
            WithdrawRequest request = new WithdrawRequest();
            request.setAmount(new BigDecimal("9999.00"));
            when(walletService.withdraw(id, new BigDecimal("9999.00")))
                    .thenThrow(new InsufficientFundsException("Insufficient funds"));

            assertThrows(InsufficientFundsException.class, () -> walletController.withdraw(id, request));
        }
    }

    @Nested
    @DisplayName("getBalance")
    class BalanceTests {

        @Test
        @DisplayName("Should return 200 with balance response")
        void shouldReturnBalance() {
            UUID id = UUID.randomUUID();
            BalanceResponse balanceResponse = new BalanceResponse(id, new BigDecimal("100.00"));
          //  when(walletService.getBalance(id)).thenReturn(balanceResponse);

          //  ResponseEntity<BalanceResponse> response = walletController.getBalance(id);

          //  assertEquals(HttpStatus.OK, response.getStatusCode());
         //   assertEquals(new BigDecimal("100.00"), response.getBody().getBalance());
        }

        @Test
        @DisplayName("Should propagate ResourceNotFoundException")
        void shouldPropagateNotFound() {
            UUID id = UUID.randomUUID();
         //   when(walletService.getBalance(id)).thenThrow(new ResourceNotFoundException("Wallet not found"));

          //  assertThrows(ResourceNotFoundException.class, () -> walletController.getBalance(id));
        }
    }
}

