package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "DTO запроса изменения баланса карты")
public class CardBalanceUpdateRequest {

    @Schema(description = "Новый баланс карты", example = "50000.00")
    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal balance;

    public CardBalanceUpdateRequest() {
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

}
