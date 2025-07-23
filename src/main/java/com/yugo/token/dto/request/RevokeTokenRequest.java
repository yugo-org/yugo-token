package com.yugo.token.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class RevokeTokenRequest {

    @Schema(description = "Token to be revoked", required = true)
    @NotBlank(message = "Token must not be blank")
    private String token;

    @Schema(description = "Unique ID of the device that issued the token", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
    @NotBlank(message = "Device ID must not be blank")
    private UUID deviceId;

    @Schema(description = "User ID associated with the token, if applicable", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID userId; // Optional, used for token revocation

    @Schema(description = "Reason for revoking the token",required = true, example = "User requested revocation")
    private String reason;



}
