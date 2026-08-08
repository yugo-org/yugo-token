package com.yugo.token.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/** Verified claims of a ticket (HOLD) token. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HoldTokenClaims {
    private UUID userId;
    private UUID holdId;
    private BigDecimal lockedAmount;
    private long issuedAt;
    private long expiresAt;
}
