package com.example.bankcards.controller;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @Operation(
            summary = "Создать карту",
            description = "Создает новую банковскую карту для указанного пользователя. Доступно только администратору"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Card created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CardResponse> createCard(
            @Valid @RequestBody CreateCardRequest request
    ) {
        CardResponse response = cardService.createCard(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Получить все карты",
            description = "Возвращает список всех карт с пагинацией. Доступно только администратору"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<CardResponse>> getAllCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        Page<CardResponse> response = cardService.getAllCards(pageable);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Получить карту по id",
            description = "Возвращает информацию о карте по идентификатору. Доступно только администратору"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{cardId}")
    public ResponseEntity<CardResponse> getCardById(
            @PathVariable UUID cardId
    ) {
        CardResponse response = cardService.getCardById(cardId);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Изменить статус карты",
            description = "Изменяет статус карты, например ACTIVE или BLOCKED. Доступно только администратору"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{cardId}/status")
    public ResponseEntity<CardResponse> updateStatus(
            @PathVariable UUID cardId,
            @Valid @RequestBody CardStatusUpdateRequest request
    ) {
        CardResponse response = cardService.updateCardStatus(cardId, request);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Изменить баланс карты",
            description = "Устанавливает новый баланс карты. Доступно только администратору"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{cardId}/balance")
    public ResponseEntity<CardResponse> updateBalance(
            @PathVariable UUID cardId,
            @Valid @RequestBody CardBalanceUpdateRequest request
    ) {
        CardResponse response = cardService.updateCardBalance(cardId, request);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Удалить карту",
            description = "Удаляет карту по идентификатору. Доступно только администратору"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Card deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(
            @PathVariable UUID cardId
    ) {
        cardService.deleteCard(cardId);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Получить свои карты",
            description = "Возвращает список карт текущего пользователя с пагинацией, сортировкой и необязательной фильтрацией по статусу"
    )
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public ResponseEntity<Page<CardResponse>> getMyCards(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) CardStatus status
    ) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CardResponse> response = (status == null)
                ? cardService.getCurrentUserCards(username, pageable)
                : cardService.getCurrentUserCardsByStatus(username, status, pageable);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Получить свою карту по id",
            description = "Возвращает информацию о конкретной карте текущего пользователя"
    )
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me/{cardId}")
    public ResponseEntity<CardResponse> getMyCard(
            Authentication authentication,
            @PathVariable UUID cardId
    ) {
        String username = authentication.getName();

        CardResponse response = cardService.getCurrentUserCard(username, cardId);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Получить баланс своей карты",
            description = "Возвращает баланс конкретной карты текущего пользователя"
    )
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me/{cardId}/balance")
    public ResponseEntity<CardBalanceResponse> getMyCardBalance(
            Authentication authentication,
            @PathVariable UUID cardId
    ) {
        String username = authentication.getName();

        CardBalanceResponse response = cardService.getCurrentUserCardBalance(username, cardId);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Запросить блокировку карты",
            description = "Создает запрос на блокировку карты текущего пользователя"
    )
    @PreAuthorize("hasRole('USER')")
    @PatchMapping("/me/{cardId}/block-request")
    public ResponseEntity<CardResponse> requestBlock(
            Authentication authentication,
            @PathVariable UUID cardId
    ) {
        String username = authentication.getName();

        CardResponse response = cardService.requestBlock(username, cardId);

        return ResponseEntity.ok(response);
    }

}
