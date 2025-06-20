package com.yugo.token.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class ProvisionTokenCreateRequest {

    private String description;

    // The adminId is the ID of the user creating the token, not the device
    @NotNull
    private UUID adminId;

    @NotNull(message = "ExpiresAt must be provided")
    @Future(message = "ExpiresAt must be a future timestamp")
    private Instant expiresAt;
}
