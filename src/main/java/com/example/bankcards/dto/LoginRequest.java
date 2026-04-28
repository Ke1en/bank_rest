package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO запроса аутентификации пользователя")
public class LoginRequest {

    @Schema(description = "Имя пользователя", example = "Admin")
    @NotBlank
    private String username;

    @Schema(description = "Пароль пользователя", example = "11111111")
    @NotBlank
    private String password;

    public LoginRequest() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
