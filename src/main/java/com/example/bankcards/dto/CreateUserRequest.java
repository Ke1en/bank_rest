package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "DTO запроса создания пользователя")
public class CreateUserRequest {

    @Schema(description = "Email пользователя", example = "user1@test.com")
    @NotBlank
    @Size(max = 254)
    private String email;

    @Schema(description = "Имя пользователя", example = "user1")
    @NotBlank
    @Size(max = 100)
    private String username;

    @Schema(description = "Пароль пользователя", example = "12345678")
    @NotBlank
    @Size(min = 8, max = 100)
    private String password;

    @Schema(description = "Имя пользователя", example = "Ivan")
    @Size(max = 100)
    private String firstName;

    @Schema(description = "Фамилия пользователя", example = "Ivanov")
    @Size(max = 100)
    private String lastName;

    public CreateUserRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

}
