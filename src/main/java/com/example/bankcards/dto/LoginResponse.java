package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO ответа при успешной аутентификации")
public class LoginResponse {

    @Schema(description = "JWT-токен", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "Тип токена", example = "Bearer")
    private String tokenType = "Bearer";

    public LoginResponse() {
    }

    public LoginResponse(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

}
