package com.yugo.token.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class RevokeTokenRequest {
    private String token;
    private String deviceId;
    private UUID userId; // Optional, used for token revocation
    private String reason;

}
