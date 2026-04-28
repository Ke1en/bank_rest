package com.example.bankcards.dto;

import com.example.bankcards.entity.CurrencyType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "DTO запроса создания банковской карты")
public class CreateCardRequest {

    @Schema(description = "Идентификатор пользователя-владельца карты", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    @NotNull
    private UUID userId;

    @Schema(description = "Номер карты", example = "1234567812345678")
    @NotBlank
    private String cardNumber;

    @Schema(description = "Имя держателя карты", example = "IVAN IVANOV")
    @NotBlank
    private String cardHolderName;

    @Schema(description = "Срок действия карты", example = "2030-04-26")
    @NotNull
    @Future
    private LocalDate expirationDate;

    @Schema(description = "Валюта карты", example = "RUB")
    @NotNull
    private CurrencyType currency;

    public CreateCardRequest() {
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public CurrencyType getCurrency() {
        return currency;
    }

    public void setCurrency(CurrencyType currency) {
        this.currency = currency;
    }

}
