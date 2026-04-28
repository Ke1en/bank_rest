package com.example.bankcards.service;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardEncryptionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;
    private final CardEncryptionService cardEncryptionService;

    public CardService(CardRepository cardRepository, UserRepository userRepository, CardMapper cardMapper, CardEncryptionService cardEncryptionService) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.cardMapper = cardMapper;
        this.cardEncryptionService = cardEncryptionService;
    }

    @Transactional
    public CardResponse createCard(CreateCardRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        validateCardNumber(request.getCardNumber());

        Card card = new Card();

        card.setUser(user);
        card.setCardNumberEncrypted(cardEncryptionService.encrypt(request.getCardNumber()));
        card.setCardNumberMasked(maskCardNumber(request.getCardNumber()));
        card.setCardHolderName(request.getCardHolderName());
        card.setExpirationDate(request.getExpirationDate());
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.ZERO);
        card.setCurrency(request.getCurrency());
        card.setBlockRequested(false);

        Card savedCard = cardRepository.save(card);

        return cardMapper.toResponse(savedCard);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCards(Pageable pageable) {
        return cardRepository.findAll(pageable)
                .map(cardMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CardResponse getCardById(UUID cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        return cardMapper.toResponse(card);
    }

    @Transactional
    public CardResponse updateCardStatus(UUID cardId, CardStatusUpdateRequest request) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        card.setStatus(request.getStatus());

        if (request.getStatus() == CardStatus.BLOCKED) {
            card.setBlockRequested(false);
        }

        Card savedCard = cardRepository.save(card);

        return cardMapper.toResponse(savedCard);
    }

    @Transactional
    public CardResponse updateCardBalance(UUID cardId, CardBalanceUpdateRequest request) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        card.setBalance(request.getBalance());

        Card savedCard = cardRepository.save(card);

        return cardMapper.toResponse(savedCard);
    }

    @Transactional
    public void deleteCard(UUID cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        cardRepository.delete(card);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getCurrentUserCards(String username, Pageable pageable) {
        User user = getUserByUsername(username);

        return cardRepository.findAllByUserId(user.getId(), pageable)
                .map(cardMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getCurrentUserCardsByStatus(String username, CardStatus status, Pageable pageable) {
        User user = getUserByUsername(username);

        return cardRepository.findAllByUserIdAndStatus(user.getId(), status, pageable)
                .map(cardMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CardResponse getCurrentUserCard(String username, UUID cardId) {
        User user = getUserByUsername(username);

        Card card = cardRepository.findByIdAndUserId(cardId, user.getId())
                .orElseThrow(() -> new NotFoundException("Card not found"));

        return cardMapper.toResponse(card);
    }

    @Transactional(readOnly = true)
    public CardBalanceResponse getCurrentUserCardBalance(String username, UUID cardId) {
        User user = getUserByUsername(username);

        Card card = cardRepository.findByIdAndUserId(cardId, user.getId())
                .orElseThrow(() -> new NotFoundException("Card not found"));

        CardBalanceResponse response = new CardBalanceResponse();

        response.setCardId(card.getId());
        response.setBalance(card.getBalance());

        return response;
    }

    @Transactional
    public CardResponse requestBlock(String username, UUID cardId) {
        User user = getUserByUsername(username);

        Card card = cardRepository.findByIdAndUserId(cardId, user.getId())
                .orElseThrow(() -> new NotFoundException("Card not found"));

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new BadRequestException("Card is already blocked");
        }

        card.setBlockRequested(true);

        Card savedCard = cardRepository.save(card);

        return cardMapper.toResponse(savedCard);
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private String maskCardNumber(String cardNumber) {
        String lastFourDigits = cardNumber.substring(cardNumber.length() - 4);

        return "**** **** **** " + lastFourDigits;
    }

    private void validateCardNumber(String cardNumber) {
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new BadRequestException("Card number must be 16 digits");
        }
    }

}
