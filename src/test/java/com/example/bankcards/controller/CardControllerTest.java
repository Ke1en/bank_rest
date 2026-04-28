package com.example.bankcards.controller;

import com.example.bankcards.config.ControllerTestSecurityConfig;
import com.example.bankcards.dto.*;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.CurrencyType;
import com.example.bankcards.exception.GlobalExceptionHandler;
import com.example.bankcards.security.JwtAuthenticationFilter;
import com.example.bankcards.service.CardService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = CardController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@Import({ControllerTestSecurityConfig.class, GlobalExceptionHandler.class})
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CardService cardService;

    private CardResponse buildCardResponse() {
        CardResponse response = new CardResponse();
        response.setId(UUID.randomUUID());
        response.setUserId(UUID.randomUUID());
        response.setCardNumberMasked("**** **** **** 1234");
        response.setCardHolderName("Ivan Ivanov");
        response.setExpirationDate(LocalDate.now().plusYears(1));
        response.setStatus(CardStatus.ACTIVE);
        response.setBalance(BigDecimal.valueOf(1000));
        response.setCurrency(CurrencyType.RUB);
        response.setBlockRequested(false);
        return response;
    }

    private CardBalanceResponse buildBalanceResponse() {
        CardBalanceResponse response = new CardBalanceResponse();
        response.setCardId(UUID.randomUUID());
        response.setBalance(BigDecimal.valueOf(1000));
        return response;
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCard_shouldReturn201_forAdmin() throws Exception {
        CreateCardRequest request = new CreateCardRequest();

        request.setUserId(UUID.randomUUID());
        request.setCardNumber("1234567812345678");
        request.setCardHolderName("Ivan Ivanov");
        request.setExpirationDate(LocalDate.now().plusYears(1));
        request.setCurrency(CurrencyType.RUB);

        when(cardService.createCard(any(CreateCardRequest.class))).thenReturn(buildCardResponse());

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cardNumberMasked").value("**** **** **** 1234"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createCard_shouldReturn403_forUser() throws Exception {
        CreateCardRequest request = new CreateCardRequest();

        request.setUserId(UUID.randomUUID());
        request.setCardNumber("1234567812345678");
        request.setCardHolderName("Ivan Ivanov");
        request.setExpirationDate(LocalDate.now().plusYears(1));
        request.setCurrency(CurrencyType.RUB);

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyCards_shouldReturn200() throws Exception {
        when(cardService.getCurrentUserCards(eq("user1"), any()))
                .thenReturn(new PageImpl<>(List.of(buildCardResponse()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/cards/me")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].cardNumberMasked").value("**** **** **** 1234"));
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyCards_shouldReturn200_whenStatusProvided() throws Exception {
        when(cardService.getCurrentUserCardsByStatus(eq("user1"), eq(CardStatus.ACTIVE), any()))
                .thenReturn(new PageImpl<>(List.of(buildCardResponse()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/cards/me")
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyCard_shouldReturn200() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(cardService.getCurrentUserCard("user1", cardId)).thenReturn(buildCardResponse());

        mockMvc.perform(get("/cards/me/{cardId}", cardId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void requestBlock_shouldReturn200() throws Exception {
        UUID cardId = UUID.randomUUID();
        CardResponse response = buildCardResponse();

        response.setBlockRequested(true);

        when(cardService.requestBlock("user1", cardId)).thenReturn(response);

        mockMvc.perform(patch("/cards/me/{cardId}/block-request", cardId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blockRequested").value(true));
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyCardBalance_shouldReturn200() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(cardService.getCurrentUserCardBalance("user1", cardId)).thenReturn(buildBalanceResponse());

        mockMvc.perform(get("/cards/me/{cardId}/balance", cardId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllCards_shouldReturn200_forAdmin() throws Exception {
        when(cardService.getAllCards(any()))
                .thenReturn(new PageImpl<>(List.of(buildCardResponse()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/cards")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getCardById_shouldReturn200_forAdmin() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(cardService.getCardById(cardId)).thenReturn(buildCardResponse());

        mockMvc.perform(get("/cards/{cardId}", cardId))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatus_shouldReturn200_forAdmin() throws Exception {
        UUID cardId = UUID.randomUUID();
        CardStatusUpdateRequest request = new CardStatusUpdateRequest();

        request.setStatus(CardStatus.BLOCKED);

        CardResponse response = buildCardResponse();

        response.setStatus(CardStatus.BLOCKED);

        when(cardService.updateCardStatus(eq(cardId), any(CardStatusUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(patch("/cards/{cardId}/status", cardId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateBalance_shouldReturn200_forAdmin() throws Exception {
        UUID cardId = UUID.randomUUID();
        CardBalanceUpdateRequest request = new CardBalanceUpdateRequest();

        request.setBalance(BigDecimal.valueOf(5000));

        CardResponse response = buildCardResponse();

        response.setBalance(BigDecimal.valueOf(5000));

        when(cardService.updateCardBalance(eq(cardId), any(CardBalanceUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(patch("/cards/{cardId}/balance", cardId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(5000));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCard_shouldReturn204_forAdmin() throws Exception {
        UUID cardId = UUID.randomUUID();

        mockMvc.perform(delete("/cards/{cardId}", cardId))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllCards_shouldReturn403_forUser() throws Exception {
        mockMvc.perform(get("/cards"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyCard_shouldReturn404_whenNotFound() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(cardService.getCurrentUserCard("user1", cardId))
                .thenThrow(new com.example.bankcards.exception.NotFoundException("Card not found"));

        mockMvc.perform(get("/cards/me/{cardId}", cardId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Card not found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatus_shouldReturn400_whenRequestInvalid() throws Exception {
        UUID cardId = UUID.randomUUID();
        CardStatusUpdateRequest request = new CardStatusUpdateRequest();

        request.setStatus(null);

        mockMvc.perform(patch("/cards/{cardId}/status", cardId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateBalance_shouldReturn400_whenRequestInvalid() throws Exception {
        UUID cardId = UUID.randomUUID();
        CardBalanceUpdateRequest request = new CardBalanceUpdateRequest();

        request.setBalance(null);

        mockMvc.perform(patch("/cards/{cardId}/balance", cardId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getCardById_shouldReturn404_whenNotFound() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(cardService.getCardById(cardId))
                .thenThrow(new com.example.bankcards.exception.NotFoundException("Card not found"));

        mockMvc.perform(get("/cards/{cardId}", cardId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Card not found"));
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyCardBalance_shouldReturn404_whenNotFound() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(cardService.getCurrentUserCardBalance("user1", cardId))
                .thenThrow(new com.example.bankcards.exception.NotFoundException("Card not found"));

        mockMvc.perform(get("/cards/me/{cardId}/balance", cardId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Card not found"));
    }

}
