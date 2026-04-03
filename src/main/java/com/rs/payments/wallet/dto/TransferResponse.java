package com.rs.payments.wallet.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponse {

    @Schema(description = "Source wallet ID")
    private UUID fromWalletId;

    @Schema(description = "Destination wallet ID")
    private UUID toWalletId;

    @Schema(description = "Amount transferred")
    private BigDecimal amount;

    @Schema(description = "New balance of the source wallet")
    private BigDecimal fromWalletBalance;

    @Schema(description = "Timestamp of the transfer")
    private LocalDateTime timestamp;
}
