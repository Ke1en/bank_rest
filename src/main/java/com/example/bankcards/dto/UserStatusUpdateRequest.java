package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO запроса изменения статуса активности пользователя")
public class UserStatusUpdateRequest {

    @Schema(description = "Новый статус активности пользователя", example = "false")
    @NotNull
    private Boolean enabled;

    public UserStatusUpdateRequest() {
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

}
