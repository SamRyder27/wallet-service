package com.rs.payments.wallet.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should return 404 for ResourceNotFoundException")
    void shouldHandle404() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleNotFound(new ResourceNotFoundException("Wallet not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(404, response.getBody().status());
        assertEquals("Wallet not found", response.getBody().message());
    }

    @Test
    @DisplayName("Should return 400 for InsufficientFundsException")
    void shouldHandle400InsufficientFunds() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleInsufficientFunds(new InsufficientFundsException("Not enough"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().status());
    }

    @Test
    @DisplayName("Should return 400 for WalletAlreadyExistsException")
    void shouldHandle400WalletExists() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleWalletAlreadyExists(new WalletAlreadyExistsException("Already has wallet"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().status());
    }

    @Test
    @DisplayName("Should return 400 for IllegalArgumentException")
    void shouldHandle400IllegalArg() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleIllegalArgument(new IllegalArgumentException("Bad value"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Bad value", response.getBody().message());
    }

    @Test
    @DisplayName("Should return 409 for DataIntegrityViolationException with unique constraint")
    void shouldHandle409ForUniqueConstraint() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException(
                "unique constraint violation");

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleDataIntegrity(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().status());
    }

    @Test
    @DisplayName("Should return 400 for MethodArgumentNotValidException")
    void shouldHandle400ForValidation() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new FieldError("target", "amount", "must be greater than 0"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleValidation(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody().message());
    }
}
