package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO запроса изменения статуса карты")
public class CardStatusUpdateRequest {

    @Schema(description = "Новый статус карты", example = "BLOCKED")
    @NotNull
    private CardStatus status;

    public CardStatusUpdateRequest() {
    }

    public CardStatus getStatus() {
        return status;
    }

    public void setStatus(CardStatus status) {
        this.status = status;
    }

}
