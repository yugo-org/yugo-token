package com.yugo.token.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HoldTokenResponse {
    private String token;
    private long expiresAt;
}
