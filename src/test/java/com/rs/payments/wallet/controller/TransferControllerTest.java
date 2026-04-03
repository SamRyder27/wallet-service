package com.rs.payments.wallet.controller;

import com.rs.payments.wallet.dto.TransferRequest;
import com.rs.payments.wallet.dto.TransferResponse;
import com.rs.payments.wallet.exception.InsufficientFundsException;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.service.WalletService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransferControllerTest {

    @Mock
    private WalletService walletService;

    @InjectMocks
    private TransferController transferController;

    @Test
    @DisplayName("Should return 200 with transfer response on success")
    void shouldReturn200OnSuccess() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("25.00");

        TransferRequest request = new TransferRequest();
        request.setFromWalletId(fromId);
        request.setToWalletId(toId);
        request.setAmount(amount);

        TransferResponse transferResponse = new TransferResponse(
                fromId, toId, amount, new BigDecimal("75.00"), LocalDateTime.now());
        when(walletService.transfer(fromId, toId, amount)).thenReturn(transferResponse);

        ResponseEntity<TransferResponse> response = transferController.transfer(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(fromId, response.getBody().getFromWalletId());
        assertEquals(toId, response.getBody().getToWalletId());
        assertEquals(amount, response.getBody().getAmount());
    }

    @Test
    @DisplayName("Should propagate InsufficientFundsException")
    void shouldPropagateInsufficientFunds() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        TransferRequest request = new TransferRequest();
        request.setFromWalletId(fromId);
        request.setToWalletId(toId);
        request.setAmount(new BigDecimal("9999.00"));
        when(walletService.transfer(fromId, toId, new BigDecimal("9999.00")))
                .thenThrow(new InsufficientFundsException("Insufficient funds"));

        assertThrows(InsufficientFundsException.class, () -> transferController.transfer(request));
    }

    @Test
    @DisplayName("Should propagate ResourceNotFoundException")
    void shouldPropagateNotFound() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        TransferRequest request = new TransferRequest();
        request.setFromWalletId(fromId);
        request.setToWalletId(toId);
        request.setAmount(new BigDecimal("10.00"));
        when(walletService.transfer(fromId, toId, new BigDecimal("10.00")))
                .thenThrow(new ResourceNotFoundException("Wallet not found"));

        assertThrows(ResourceNotFoundException.class, () -> transferController.transfer(request));
    }
}