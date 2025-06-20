package com.yugo.token.dto.response;


import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class QrCodeResponse {
    private String token;
    private String qrCodeBase64;
    private Instant expiresAt;
}
