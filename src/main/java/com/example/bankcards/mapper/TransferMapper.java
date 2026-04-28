package com.example.bankcards.mapper;

import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Transfer;
import org.springframework.stereotype.Component;

@Component
public class TransferMapper {

    public TransferResponse toResponse(Transfer transfer) {
        TransferResponse response = new TransferResponse();

        response.setId(transfer.getId());
        response.setFromCardId(transfer.getFromCard().getId());
        response.setToCardId(transfer.getToCard().getId());
        response.setAmount(transfer.getAmount());
        response.setStatus(transfer.getStatus());
        response.setDescription(transfer.getDescription());
        response.setCreatedAt(transfer.getCreatedAt());
        response.setProcessedAt(transfer.getProcessedAt());

        return response;
    }

}
