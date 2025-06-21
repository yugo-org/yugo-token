package com.yugo.token.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TokenRequest {
    @Schema(description = "Token to be validated or used", required = true)
    @NotBlank(message = "Token cannot be blank")
    private String token;

    @Schema(description = "Unique ID of the device that issued the token", required = true, example = "tap-device-123")
    @NotBlank(message = "Device ID cannot be blank")
    private String deviceId;

    @Schema(description = "User ID associated with the token, if applicable", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId; // Optional, used for token generation
}
