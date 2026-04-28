package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;
import java.util.UUID;

@Schema(description = "DTO ответа с информацией о пользователе")
public class UserResponse {

    @Schema(description = "Идентификатор пользователя", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;

    @Schema(description = "Имя пользователя", example = "user1")
    private String username;

    @Schema(description = "Email пользователя", example = "user1@test.com")
    private String email;

    @Schema(description = "Имя пользователя", example = "Ivan")
    private String firstName;

    @Schema(description = "Фамилия пользователя", example = "Ivanov")
    private String lastName;

    @Schema(description = "Признак активности пользователя", example = "true")
    private boolean enabled;

    @Schema(description = "Набор ролей пользователя", example = "[\"USER\"]")
    private Set<String> roles;

    public UserResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

}
