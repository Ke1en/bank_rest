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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final TransferMapper transferMapper;

    public TransferService(TransferRepository transferRepository, CardRepository cardRepository, UserRepository userRepository, TransferMapper transferMapper) {
        this.transferRepository = transferRepository;
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.transferMapper = transferMapper;
    }

    @Transactional
    public TransferResponse transferBetweenOwnCards(String username, TransferRequest request) {
        User user = getUserByUsername(username);

        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new BadRequestException("Source and destination cards must be different");
        }

        Card fromCard = cardRepository.findByIdAndUserId(request.getFromCardId(), user.getId())
                .orElseThrow(() -> new NotFoundException("Source card not found"));

        Card toCard = cardRepository.findByIdAndUserId(request.getToCardId(), user.getId())
                .orElseThrow(() -> new NotFoundException("Destination card not found"));

        validateTransferCards(fromCard, toCard);
        validateTransferAmount(fromCard, request.getAmount());

        fromCard.setBalance(fromCard.getBalance().subtract(request.getAmount()));
        toCard.setBalance(toCard.getBalance().add(request.getAmount()));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        Transfer transfer = new Transfer();
        transfer.setFromCard(fromCard);
        transfer.setToCard(toCard);
        transfer.setAmount(request.getAmount());
        transfer.setStatus(TransferStatus.SUCCESS);
        transfer.setDescription(request.getDescription());

        Transfer savedTransfer = transferRepository.save(transfer);

        return transferMapper.toResponse(savedTransfer);
    }

    @Transactional(readOnly = true)
    public Page<TransferResponse> getMyTransfers(String username, Pageable pageable) {
        User user = getUserByUsername(username);

        return transferRepository.findAllByFromCardUserIdAndToCardUserId(user.getId(), user.getId(), pageable)
                .map(transferMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<TransferResponse> getMyCardTransfers(String username, UUID cardId, Pageable pageable) {
        User user = getUserByUsername(username);

        if (!cardRepository.existsByIdAndUserId(cardId, user.getId())) {
            throw new NotFoundException("Card not found");
        }

        return transferRepository.findAllByFromCardIdOrToCardId(cardId, cardId, pageable)
                .map(transferMapper::toResponse);
    }

    private void validateTransferAmount(Card fromCard, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Transfer amount must be greater than zero");
        }

        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds");
        }
    }

    private void validateTransferCards(Card fromCard, Card toCard) {
        if (fromCard.getStatus() != CardStatus.ACTIVE) {
            throw new BadRequestException("Source card is not active");
        }

        if (toCard.getStatus() != CardStatus.ACTIVE) {
            throw new BadRequestException("Destination card is not active");
        }

        if (fromCard.getExpirationDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Source card is expired");
        }

        if (toCard.getExpirationDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Destination card is expired");
        }
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

}
