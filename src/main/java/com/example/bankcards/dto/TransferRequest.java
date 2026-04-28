package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "DTO запроса перевода между своими картами")
public class TransferRequest {

    @Schema(description = "Идентификатор карты-источника", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    @NotNull
    private UUID fromCardId;

    @Schema(description = "Идентификатор карты-получателя", example = "3fa85f64-5717-4562-b3fc-2c963f66afa7")
    @NotNull
    private UUID toCardId;

    @Schema(description = "Сумма перевода", example = "500.00")
    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    @Schema(description = "Комментарий к переводу", example = "Перевод между своими картами")
    private String description;

    public TransferRequest() {
    }

    public UUID getFromCardId() {
        return fromCardId;
    }

    public void setFromCardId(UUID fromCardId) {
        this.fromCardId = fromCardId;
    }

    public UUID getToCardId() {
        return toCardId;
    }

    public void setToCardId(UUID toCardId) {
        this.toCardId = toCardId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}
