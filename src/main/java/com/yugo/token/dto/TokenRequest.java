package com.yugo.token.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TokenRequest {
    @NotBlank(message = "Token cannot be blank")
    private String token;

    @NotBlank(message = "Device ID cannot be blank")
    private String deviceId;
}
