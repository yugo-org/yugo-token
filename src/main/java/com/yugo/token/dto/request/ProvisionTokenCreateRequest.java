package com.yugo.token.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class ProvisionTokenCreateRequest {
    @Schema(description = "Optional description for the provisioning token")
    private String description;

    // The adminId is the ID of the user creating the token, not the device
    @Schema(description = "UUID of the admin creating the token", required = true, format = "uuid")
    @NotNull
    private UUID adminId;

    @Schema(description = "Expiration timestamp for the token in ISO8601 format", required = true, example = "2024-12-31T23:59:59Z")
    @NotNull(message = "ExpiresAt must be provided")
    @Future(message = "ExpiresAt must be a future timestamp")
    private Instant expiresAt;
}
