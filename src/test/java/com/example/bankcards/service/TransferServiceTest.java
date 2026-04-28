package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.*;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.TransferMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;
    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TransferMapper transferMapper;

    @InjectMocks
    private TransferService transferService;

    private User user;
    private Card fromCard;
    private Card toCard;
    private Transfer transfer;
    private TransferResponse transferResponse;

    @BeforeEach
    void setUp() {
        user = new User();

        fromCard = new Card();
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(1000));
        fromCard.setExpirationDate(LocalDate.now().plusYears(1));

        toCard = new Card();
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(500));
        toCard.setExpirationDate(LocalDate.now().plusYears(1));

        transfer = new Transfer();
        transfer.setFromCard(fromCard);
        transfer.setToCard(toCard);
        transfer.setAmount(BigDecimal.valueOf(100));
        transfer.setStatus(TransferStatus.SUCCESS);

        transferResponse = new TransferResponse();
        transferResponse.setStatus(TransferStatus.SUCCESS);
    }

    @Test
    void transferBetweenOwnCards_shouldTransferSuccessfully() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();
        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));
        when(transferRepository.save(any(Transfer.class))).thenReturn(transfer);
        when(transferMapper.toResponse(transfer)).thenReturn(transferResponse);

        TransferResponse response = transferService.transferBetweenOwnCards("user1", request);

        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(900), fromCard.getBalance());
        assertEquals(BigDecimal.valueOf(600), toCard.getBalance());
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenSameCard() {
        UUID cardId = UUID.randomUUID();
        TransferRequest request = new TransferRequest();

        request.setFromCardId(cardId);
        request.setToCardId(cardId);
        request.setAmount(BigDecimal.valueOf(100));

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenSourceCardNotFound() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();
        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenInsufficientFunds() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();

        fromCard.setBalance(BigDecimal.valueOf(50));

        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));

        assertThrows(BadRequestException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void getMyTransfers_shouldReturnTransfersPage() {
        UUID userId = UUID.randomUUID();
        Page<Transfer> page = new PageImpl<>(java.util.List.of(transfer));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(transferRepository.findAllByFromCardUserIdAndToCardUserId(userId, userId, PageRequest.of(0, 10)))
                .thenReturn(page);
        when(transferMapper.toResponse(transfer)).thenReturn(transferResponse);

        Page<TransferResponse> response = transferService.getMyTransfers("user1", PageRequest.of(0, 10));

        assertEquals(1, response.getContent().size());
    }

    @Test
    void getMyCardTransfers_shouldThrow_whenCardDoesNotBelongToUser() {
        UUID userId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.existsByIdAndUserId(cardId, userId)).thenReturn(false);

        assertThrows(NotFoundException.class,
                () -> transferService.getMyCardTransfers("user1", cardId, PageRequest.of(0, 10)));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenSourceCardBlocked() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();

        fromCard.setStatus(CardStatus.BLOCKED);

        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));

        assertThrows(BadRequestException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenDestinationCardBlocked() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();

        toCard.setStatus(CardStatus.BLOCKED);

        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));

        assertThrows(BadRequestException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenSourceCardExpired() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();

        fromCard.setExpirationDate(LocalDate.now().minusDays(1));

        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));

        assertThrows(BadRequestException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenDestinationCardNotFound() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();

        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void getMyTransfers_shouldReturnEmptyPage_whenNoTransfersExist() {
        UUID userId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(transferRepository.findAllByFromCardUserIdAndToCardUserId(userId, userId, PageRequest.of(0, 10)))
                .thenReturn(Page.empty());

        Page<TransferResponse> response = transferService.getMyTransfers("user1", PageRequest.of(0, 10));

        assertTrue(response.isEmpty());
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenAmountIsNull() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();
        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(null);

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));

        assertThrows(BadRequestException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenAmountIsZero() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();
        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.ZERO);

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));

        assertThrows(BadRequestException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenDestinationCardExpired() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();

        toCard.setExpirationDate(LocalDate.now().minusDays(1));

        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));

        assertThrows(BadRequestException.class, () -> transferService.transferBetweenOwnCards("user1", request));
    }

    @Test
    void getMyTransfers_shouldThrow_whenUserNotFound() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> transferService.getMyTransfers("user1", PageRequest.of(0, 10)));
    }

    @Test
    void getMyCardTransfers_shouldReturnTransfersPage() {
        UUID userId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();

        user = spy(user);

        doReturn(userId).when(user).getId();

        Page<Transfer> page = new PageImpl<>(java.util.List.of(transfer));

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.existsByIdAndUserId(cardId, userId)).thenReturn(true);
        when(transferRepository.findAllByFromCardIdOrToCardId(cardId, cardId, PageRequest.of(0, 10)))
                .thenReturn(page);
        when(transferMapper.toResponse(transfer)).thenReturn(transferResponse);

        Page<TransferResponse> response =
                transferService.getMyCardTransfers("user1", cardId, PageRequest.of(0, 10));

        assertEquals(1, response.getContent().size());
    }

    @Test
    void transferBetweenOwnCards_shouldSaveCardsAndTransfer() {
        UUID userId = UUID.randomUUID();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();
        TransferRequest request = new TransferRequest();

        request.setFromCardId(fromCardId);
        request.setToCardId(toCardId);
        request.setAmount(BigDecimal.valueOf(100));

        user = spy(user);

        doReturn(userId).when(user).getId();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(cardRepository.findByIdAndUserId(fromCardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(toCardId, userId)).thenReturn(Optional.of(toCard));
        when(transferRepository.save(any(Transfer.class))).thenReturn(transfer);
        when(transferMapper.toResponse(transfer)).thenReturn(transferResponse);

        transferService.transferBetweenOwnCards("user1", request);

        verify(cardRepository, times(2)).save(any(Card.class));
        verify(transferRepository, times(1)).save(any(Transfer.class));
    }


}
