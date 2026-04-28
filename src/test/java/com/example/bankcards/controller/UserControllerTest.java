package com.example.bankcards.controller;

import com.example.bankcards.config.ControllerTestSecurityConfig;
import com.example.bankcards.dto.CreateUserRequest;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.dto.UserStatusUpdateRequest;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.GlobalExceptionHandler;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.security.JwtAuthenticationFilter;
import com.example.bankcards.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = UserController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@Import({ControllerTestSecurityConfig.class, GlobalExceptionHandler.class})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    private UserResponse buildUserResponse() {
        UserResponse response = new UserResponse();
        response.setId(UUID.randomUUID());
        response.setUsername("user1");
        response.setEmail("user1@test.com");
        response.setFirstName("Ivan");
        response.setLastName("Ivanov");
        response.setEnabled(true);
        response.setRoles(Set.of("USER"));
        return response;
    }

    private CreateUserRequest buildValidCreateUserRequest() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("user1");
        request.setEmail("user1@test.com");
        request.setPassword("12345678");
        request.setFirstName("Ivan");
        request.setLastName("Ivanov");
        return request;
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createUser_shouldReturn201_forAdmin() throws Exception {
        CreateUserRequest request = buildValidCreateUserRequest();

        when(userService.createUser(any(CreateUserRequest.class))).thenReturn(buildUserResponse());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("user1"))
                .andExpect(jsonPath("$.email").value("user1@test.com"))
                .andExpect(jsonPath("$.enabled").value(true));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createUser_shouldReturn403_forNonAdmin() throws Exception {
        CreateUserRequest request = buildValidCreateUserRequest();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createUser_shouldReturn400_whenRequestInvalid() throws Exception {
        CreateUserRequest request = new CreateUserRequest();

        request.setUsername("");
        request.setEmail("bad-email");
        request.setPassword("123");
        request.setFirstName("Ivan");
        request.setLastName("Ivanov");

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createUser_shouldReturn400_whenServiceThrowsBadRequest() throws Exception {
        CreateUserRequest request = buildValidCreateUserRequest();

        doThrow(new BadRequestException("Username already exists"))
                .when(userService).createUser(any(CreateUserRequest.class));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllUsers_shouldReturn200_forAdmin() throws Exception {
        when(userService.getAllUsers(any()))
                .thenReturn(new PageImpl<>(List.of(buildUserResponse()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/users")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("user1"))
                .andExpect(jsonPath("$.content[0].email").value("user1@test.com"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllUsers_shouldReturn403_forNonAdmin() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserById_shouldReturn200_forAdmin() throws Exception {
        UUID userId = UUID.randomUUID();

        when(userService.getUserById(userId)).thenReturn(buildUserResponse());

        mockMvc.perform(get("/users/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user1"))
                .andExpect(jsonPath("$.email").value("user1@test.com"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getUserById_shouldReturn403_forNonAdmin() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(get("/users/{userId}", userId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserById_shouldReturn404_whenUserNotFound() throws Exception {
        UUID userId = UUID.randomUUID();

        when(userService.getUserById(userId)).thenThrow(new NotFoundException("User not found"));

        mockMvc.perform(get("/users/{userId}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserEnabled_shouldReturn200_forAdmin() throws Exception {
        UUID userId = UUID.randomUUID();
        UserStatusUpdateRequest request = new UserStatusUpdateRequest();

        request.setEnabled(false);

        UserResponse response = buildUserResponse();

        response.setEnabled(false);

        when(userService.updateUserEnabled(eq(userId), any(UserStatusUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(patch("/users/{userId}/enabled", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateUserEnabled_shouldReturn403_forNonAdmin() throws Exception {
        UUID userId = UUID.randomUUID();
        UserStatusUpdateRequest request = new UserStatusUpdateRequest();

        request.setEnabled(false);

        mockMvc.perform(patch("/users/{userId}/enabled", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserEnabled_shouldReturn400_whenRequestInvalid() throws Exception {
        UUID userId = UUID.randomUUID();
        UserStatusUpdateRequest request = new UserStatusUpdateRequest();

        request.setEnabled(null);

        mockMvc.perform(patch("/users/{userId}/enabled", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserEnabled_shouldReturn404_whenUserNotFound() throws Exception {
        UUID userId = UUID.randomUUID();
        UserStatusUpdateRequest request = new UserStatusUpdateRequest();

        request.setEnabled(false);

        when(userService.updateUserEnabled(eq(userId), any(UserStatusUpdateRequest.class)))
                .thenThrow(new NotFoundException("User not found"));

        mockMvc.perform(patch("/users/{userId}/enabled", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_shouldReturn204_forAdmin() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(delete("/users/{userId}", userId))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteUser_shouldReturn403_forNonAdmin() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(delete("/users/{userId}", userId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_shouldReturn404_whenUserNotFound() throws Exception {
        UUID userId = UUID.randomUUID();

        doThrow(new NotFoundException("User not found"))
                .when(userService).deleteUser(userId);

        mockMvc.perform(delete("/users/{userId}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_shouldReturn400_whenServiceThrowsBadRequest() throws Exception {
        UUID userId = UUID.randomUUID();

        doThrow(new BadRequestException("Cannot delete user with existing cards"))
                .when(userService).deleteUser(userId);

        mockMvc.perform(delete("/users/{userId}", userId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot delete user with existing cards"));
    }

}
