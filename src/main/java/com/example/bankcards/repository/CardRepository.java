package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CardRepository extends JpaRepository<Card, UUID> {

    @EntityGraph(attributePaths = "user")
    Page<Card> findAllByUserId(UUID userId, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<Card> findAllByUserIdAndStatus(UUID userId, CardStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Optional<Card> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByIdAndUserId(UUID id, UUID userId);

    boolean existsByUserId(UUID userId);

}
