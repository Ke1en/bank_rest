package com.example.bankcards.service;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.CurrencyType;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardEncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CardMapper cardMapper;
    @Mock
    private CardEncryptionService cardEncryptionService;

    @InjectMocks
    private CardService cardService;

    private User user;
    private Card card;
    private CardResponse cardResponse;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUsername("user1");

        card = new Card();
        card.setUser(user);
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.valueOf(1000));
        card.setCurrency(CurrencyType.RUB);
        card.setCardHolderName("Ivan Ivanov");
        card.setCardNumberMasked("**** **** **** 1234");
        card.setExpirationDate(LocalDate.now().plusYears(2));

        cardResponse = new CardResponse();
        cardResponse.setCardNumberMasked("**** **** **** 1234");
    }

    @Test
    void createCard_shouldCreateSuccessfully() {
        UUID userId = UUID.randomUUID();
        CreateCardRequest request = new CreateCardRequest();

        request.setUserId(userId);
        request.setCardNumber("1234567812345678");
        request.setCardHolderName("Ivan Ivanov");
        request.setExpirationDate(LocalDate.now().plusYears(2));
        request.setCurrency(CurrencyType.RUB);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cardEncryptionService.encrypt("1234567812345678")).thenReturn("encrypted");
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        when(cardMapper.toResponse(card)).thenReturn(cardResponse);

        CardResponse response = cardService.createCard(request);

        assertNotNull(response);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCard_shouldThrow_whenCardNumberInvalid() {
        CreateCardRequest request = new CreateCardRequest();

        request.setUserId(UUID.randomUUID());
        request.setCardNumber("123");
        request.setCardHolderName("Ivan Ivanov");
        request.setExpirationDate(LocalDate.now().plusYears(2));
        request.setCurrency(CurrencyType.RUB);

        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class, () -> cardService.createCard(request));
    }

    @Test
    void getCurrentUserCard_shouldReturnCard() {
        UUID cardId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        user.setCreatedAt(java.time.LocalDateTime.now());

        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(card));
        when(cardMapper.toResponse(card)).thenReturn(cardResponse);

        CardResponse response = cardService.getCurrentUserCard("user1", cardId);

        assertNotNull(response);
    }

    @Test
    void requestBlock_shouldThrow_whenCardAlreadyBlocked() {
        UUID cardId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        card.setStatus(CardStatus.BLOCKED);

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(card));

        assertThrows(BadRequestException.class, () -> cardService.requestBlock("user1", cardId));
    }

    @Test
    void updateCardStatus_shouldUpdateStatus() {
        UUID cardId = UUID.randomUUID();
        CardStatusUpdateRequest request = new CardStatusUpdateRequest();

        request.setStatus(CardStatus.BLOCKED);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cardMapper.toResponse(any(Card.class))).thenReturn(cardResponse);

        CardResponse response = cardService.updateCardStatus(cardId, request);

        assertNotNull(response);
        assertEquals(CardStatus.BLOCKED, card.getStatus());
    }

    @Test
    void getCurrentUserCardBalance_shouldReturnBalance() {
        UUID cardId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(card));

        CardBalanceResponse response = cardService.getCurrentUserCardBalance("user1", cardId);

        assertEquals(BigDecimal.valueOf(1000), response.getBalance());
    }

    @Test
    void updateCardBalance_shouldUpdateBalance() {
        UUID cardId = UUID.randomUUID();
        CardBalanceUpdateRequest request = new CardBalanceUpdateRequest();

        request.setBalance(BigDecimal.valueOf(5000));

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cardMapper.toResponse(any(Card.class))).thenReturn(cardResponse);

        CardResponse response = cardService.updateCardBalance(cardId, request);

        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(5000), card.getBalance());
    }

    @Test
    void deleteCard_shouldDeleteCard() {
        UUID cardId = UUID.randomUUID();

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        cardService.deleteCard(cardId);

        verify(cardRepository).delete(card);
    }

    @Test
    void createCard_shouldThrow_whenUserNotFound() {
        CreateCardRequest request = new CreateCardRequest();

        request.setUserId(UUID.randomUUID());
        request.setCardNumber("1234567812345678");
        request.setCardHolderName("Ivan Ivanov");
        request.setExpirationDate(LocalDate.now().plusYears(1));
        request.setCurrency(CurrencyType.RUB);

        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.createCard(request));
    }

    @Test
    void requestBlock_shouldThrow_whenCardNotFound() {
        UUID cardId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.requestBlock("user1", cardId));
    }

    @Test
    void getCurrentUserCardBalance_shouldThrow_whenCardNotFound() {
        UUID cardId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.getCurrentUserCardBalance("user1", cardId));
    }

    @Test
    void updateCardStatus_shouldThrow_whenCardNotFound() {
        UUID cardId = UUID.randomUUID();
        CardStatusUpdateRequest request = new CardStatusUpdateRequest();

        request.setStatus(CardStatus.BLOCKED);

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.updateCardStatus(cardId, request));
    }

    @Test
    void updateCardBalance_shouldThrow_whenCardNotFound() {
        UUID cardId = UUID.randomUUID();
        CardBalanceUpdateRequest request = new CardBalanceUpdateRequest();

        request.setBalance(BigDecimal.valueOf(1000));

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.updateCardBalance(cardId, request));
    }

    @Test
    void deleteCard_shouldThrow_whenCardNotFound() {
        UUID cardId = UUID.randomUUID();

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.deleteCard(cardId));
    }

    @Test
    void getCurrentUserCards_shouldReturnEmptyPage() {
        UUID userId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findAllByUserId(userId, PageRequest.of(0, 10)))
                .thenReturn(Page.empty());

        Page<CardResponse> response = cardService.getCurrentUserCards("user1", PageRequest.of(0, 10));

        assertTrue(response.isEmpty());
    }

    @Test
    void getCurrentUserCardsByStatus_shouldReturnFilteredPage() {
        UUID userId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        Page<Card> page = new PageImpl<>(java.util.List.of(card));

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findAllByUserIdAndStatus(userId, CardStatus.ACTIVE, PageRequest.of(0, 10)))
                .thenReturn(page);
        when(cardMapper.toResponse(card)).thenReturn(cardResponse);

        Page<CardResponse> response =
                cardService.getCurrentUserCardsByStatus("user1", CardStatus.ACTIVE, PageRequest.of(0, 10));

        assertEquals(1, response.getContent().size());
    }

    @Test
    void getCurrentUserCard_shouldThrow_whenUserNotFound() {
        UUID cardId = UUID.randomUUID();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.getCurrentUserCard("user1", cardId));
    }

    @Test
    void requestBlock_shouldThrow_whenUserNotFound() {
        UUID cardId = UUID.randomUUID();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.requestBlock("user1", cardId));
    }

    @Test
    void getCardById_shouldThrow_whenCardNotFound() {
        UUID cardId = UUID.randomUUID();

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.getCardById(cardId));
    }

    @Test
    void createCard_shouldEncryptAndMaskCardNumber() {
        UUID userId = UUID.randomUUID();
        CreateCardRequest request = new CreateCardRequest();

        request.setUserId(userId);
        request.setCardNumber("1234567812345678");
        request.setCardHolderName("Ivan Ivanov");
        request.setExpirationDate(LocalDate.now().plusYears(1));
        request.setCurrency(CurrencyType.RUB);

        ArgumentCaptor<Card> captor = ArgumentCaptor.forClass(Card.class);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cardEncryptionService.encrypt("1234567812345678")).thenReturn("encrypted-value");
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        when(cardMapper.toResponse(card)).thenReturn(cardResponse);

        cardService.createCard(request);

        verify(cardRepository).save(captor.capture());

        Card savedCard = captor.getValue();

        assertEquals("encrypted-value", savedCard.getCardNumberEncrypted());
        assertEquals("**** **** **** 5678", savedCard.getCardNumberMasked());
    }

}
