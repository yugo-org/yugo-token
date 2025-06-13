package com.yugo.token.repository;

import com.yugo.token.model.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserTokenRepository extends JpaRepository<UserToken, UUID> {

    @Query("SELECT ut FROM UserToken ut " +
            "WHERE ut.tokenHash = :tokenHash " +
            "AND ut.deviceId = :deviceId " +
            "AND ut.expiresAt > :now")
    Optional<UserToken> findValidToken(
            @Param("tokenHash") byte[] tokenHash,
            @Param("deviceId") String deviceId,
            @Param("now") Instant now);
}
