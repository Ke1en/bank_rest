package com.example.bankcards.mapper;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import org.springframework.stereotype.Component;

@Component
public class CardMapper {

    public CardResponse toResponse(Card card) {
        CardResponse response = new CardResponse();

        response.setId(card.getId());
        response.setUserId(card.getUser().getId());
        response.setCardNumberMasked(card.getCardNumberMasked());
        response.setCardHolderName(card.getCardHolderName());
        response.setExpirationDate(card.getExpirationDate());
        response.setStatus(card.getStatus());
        response.setBalance(card.getBalance());
        response.setCurrency(card.getCurrency());
        response.setBlockRequested(card.isBlockRequested());

        return response;
    }

}
