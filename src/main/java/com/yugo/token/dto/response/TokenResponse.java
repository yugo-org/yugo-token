package com.yugo.token.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {
    private UUID userId;

    private String message;
    private long timestamp = System.currentTimeMillis();



}
