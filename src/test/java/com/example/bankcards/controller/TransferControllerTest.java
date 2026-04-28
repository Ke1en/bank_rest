package com.example.bankcards.controller;

import com.example.bankcards.config.ControllerTestSecurityConfig;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.TransferStatus;
import com.example.bankcards.exception.GlobalExceptionHandler;
import com.example.bankcards.security.JwtAuthenticationFilter;
import com.example.bankcards.service.TransferService;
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
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = TransferController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@Import({ControllerTestSecurityConfig.class, GlobalExceptionHandler.class})
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TransferService transferService;

    private TransferResponse buildTransferResponse() {
        TransferResponse response = new TransferResponse();
        response.setId(UUID.randomUUID());
        response.setFromCardId(UUID.randomUUID());
        response.setToCardId(UUID.randomUUID());
        response.setAmount(BigDecimal.valueOf(100));
        response.setStatus(TransferStatus.SUCCESS);
        response.setDescription("test transfer");
        return response;
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void transferBetweenOwnCards_shouldReturn201() throws Exception {
        TransferRequest request = new TransferRequest();

        request.setFromCardId(UUID.randomUUID());
        request.setToCardId(UUID.randomUUID());
        request.setAmount(BigDecimal.valueOf(100));
        request.setDescription("test transfer");

        when(transferService.transferBetweenOwnCards(eq("user1"), any(TransferRequest.class)))
                .thenReturn(buildTransferResponse());

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void transferBetweenOwnCards_shouldReturn400_whenInvalidRequest() throws Exception {
        TransferRequest request = new TransferRequest();

        request.setAmount(BigDecimal.ZERO);

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyTransfers_shouldReturn200() throws Exception {
        when(transferService.getMyTransfers(eq("user1"), any()))
                .thenReturn(new PageImpl<>(List.of(buildTransferResponse()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/transfers")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("SUCCESS"));
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyCardTransfers_shouldReturn200() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(transferService.getMyCardTransfers(eq("user1"), eq(cardId), any()))
                .thenReturn(new PageImpl<>(List.of(buildTransferResponse()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/transfers/cards/{cardId}", cardId)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void transferBetweenOwnCards_shouldReturn403_forAdmin() throws Exception {
        TransferRequest request = new TransferRequest();

        request.setFromCardId(UUID.randomUUID());
        request.setToCardId(UUID.randomUUID());
        request.setAmount(BigDecimal.valueOf(100));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void getMyCardTransfers_shouldReturn404_whenCardNotFound() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(transferService.getMyCardTransfers(eq("user1"), eq(cardId), any()))
                .thenThrow(new com.example.bankcards.exception.NotFoundException("Card not found"));

        mockMvc.perform(get("/transfers/cards/{cardId}", cardId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Card not found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getMyTransfers_shouldReturn403_forAdmin() throws Exception {
        mockMvc.perform(get("/transfers")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getMyCardTransfers_shouldReturn403_forAdmin() throws Exception {
        UUID cardId = UUID.randomUUID();

        mockMvc.perform(get("/transfers/cards/{cardId}", cardId)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void transferBetweenOwnCards_shouldReturn400_whenServiceThrowsBadRequest() throws Exception {
        TransferRequest request = new TransferRequest();

        request.setFromCardId(UUID.randomUUID());
        request.setToCardId(UUID.randomUUID());
        request.setAmount(BigDecimal.valueOf(100));
        request.setDescription("test transfer");

        when(transferService.transferBetweenOwnCards(eq("user1"), any(TransferRequest.class)))
                .thenThrow(new com.example.bankcards.exception.BadRequestException("Insufficient funds"));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient funds"));
    }

}
