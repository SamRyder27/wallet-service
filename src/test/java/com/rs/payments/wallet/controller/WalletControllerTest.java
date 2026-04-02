package com.rs.payments.wallet.controller;

import java.util.UUID;
import com.rs.payments.wallet.dto.CreateWalletRequest;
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

}
