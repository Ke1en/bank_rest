package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @Operation(
            summary = "Перевод между своими картами",
            description = "Выполняет перевод средств между двумя картами текущего пользователя"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transfer completed"),
            @ApiResponse(responseCode = "400", description = "Transfer cannot be processed"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<TransferResponse> transferBetweenOwnCards(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request
    ) {
        String username = authentication.getName();

        TransferResponse response = transferService.transferBetweenOwnCards(username, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "История своих переводов",
            description = "Возвращает историю всех переводов текущего пользователя с пагинацией"
    )
    @PreAuthorize("hasRole('USER')")
    @GetMapping
    public ResponseEntity<Page<TransferResponse>> getMyTransfers(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size);

        Page<TransferResponse> response = transferService.getMyTransfers(username, pageable);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "История переводов по карте",
            description = "Возвращает историю переводов по конкретной карте текущего пользователя"
    )
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/cards/{cardId}")
    public ResponseEntity<Page<TransferResponse>> getMyCardTransfers(
            Authentication authentication,
            @PathVariable UUID cardId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size);

        Page<TransferResponse> response = transferService.getMyCardTransfers(username, cardId, pageable);

        return ResponseEntity.ok(response);
    }

}
