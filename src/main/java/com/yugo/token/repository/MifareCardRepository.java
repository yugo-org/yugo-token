package com.yugo.token.repository;

import com.yugo.token.model.MifareCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MifareCardRepository extends JpaRepository<MifareCard, String> {
    Optional<MifareCard> findByUserId(UUID userId);
    boolean existsByCardUid(String cardUid);
    boolean existsByUserId(UUID userId);
}
