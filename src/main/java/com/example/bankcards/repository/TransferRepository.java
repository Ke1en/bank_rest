package com.example.bankcards.repository;

import com.example.bankcards.entity.Transfer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, UUID> {

    @EntityGraph(attributePaths = {"fromCard", "toCard"})
    Page<Transfer> findAllByFromCardIdOrToCardId(UUID fromCardId, UUID toCardId, Pageable pageable);

    @EntityGraph(attributePaths = {"fromCard", "toCard"})
    Page<Transfer> findAllByFromCardUserIdAndToCardUserId(UUID fromUserId, UUID toUserId, Pageable pageable);

}
