package com.yugo.token.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class TokenRequest {
    @NotBlank(message = "Token cannot be blank")
    private String token;

    @NotBlank(message = "Device ID cannot be blank")
    private String deviceId;

    private String userId; // Optional, used for token generation
}
