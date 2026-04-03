package com.rs.payments.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response containing current wallet balance")
public class BalanceResponse {

    @Schema(description = "Wallet ID")
    private UUID walletId;

    @Schema(description = "Current balance", example = "150.00")
    private BigDecimal balance;

}
