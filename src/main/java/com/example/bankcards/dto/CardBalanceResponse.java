package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "DTO ответа с балансом карты")
public class CardBalanceResponse {

    @Schema(description = "Идентификатор карты", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID cardId;

    @Schema(description = "Баланс карты", example = "12345.67")
    private BigDecimal balance;

    public CardBalanceResponse() {
    }

    public UUID getCardId() {
        return cardId;
    }

    public void setCardId(UUID cardId) {
        this.cardId = cardId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

}
