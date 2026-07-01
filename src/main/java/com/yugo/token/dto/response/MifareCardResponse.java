package com.yugo.token.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class MifareCardResponse {
    private String cardUid;
    private UUID userId;
    private Integer cardSerial;
    private String hmacHex;
    private boolean active;
    private Instant issuedAt;
    private Instant revokedAt;
    private UUID issuedBy;
    private String note;
}
