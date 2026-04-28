package com.example.bankcards.dto;

import com.example.bankcards.entity.TransferStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "DTO ответа с информацией о переводе")
public class TransferResponse {

    @Schema(description = "Идентификатор перевода", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;

    @Schema(description = "Идентификатор карты-источника", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID fromCardId;

    @Schema(description = "Идентификатор карты-получателя", example = "3fa85f64-5717-4562-b3fc-2c963f66afa7")
    private UUID toCardId;

    @Schema(description = "Сумма перевода", example = "500.00")
    private BigDecimal amount;

    @Schema(description = "Статус перевода", example = "SUCCESS")
    private TransferStatus status;

    @Schema(description = "Комментарий к переводу", example = "Перевод между своими картами")
    private String description;

    @Schema(description = "Дата и время создания перевода", example = "2026-04-26T12:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "Дата и время обработки перевода", example = "2026-04-26T12:00:00")
    private LocalDateTime processedAt;

    public TransferResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public TransferStatus getStatus() {
        return status;
    }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

}
