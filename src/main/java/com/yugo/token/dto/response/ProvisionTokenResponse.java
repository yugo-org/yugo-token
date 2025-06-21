package com.yugo.token.dto.response;

import com.yugo.token.model.ProvisionToken;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class ProvisionTokenResponse {

    @Schema(description = "UUID of the provisioning token", required = true, format = "uuid")
    private UUID token;

    @Schema(description = "Optional description for the provisioning token")
    private String description;

    @Schema(description = "UUID of the admin who created the token", required = true, format = "uuid")
    private UUID createdBy;

    @Schema(description = "Timestamp when the token was created in ISO8601 format", required = true)
    private Instant createdAt;

    @Schema(description = "Expiration timestamp of the token in ISO8601 format", required = true)
    private Instant expiresAt;

    @Schema(description = "Indicates if the token has been used", required = true)
    private boolean used;

    @Schema(description = "Timestamp when the token was used in ISO8601 format")
    private Instant usedAt;

    @Schema(description = "UUID of the device assigned to this token", format = "uuid")
    private UUID assignedDeviceId;

    public ProvisionTokenResponse(ProvisionToken entity) {
        this.token = entity.getToken();
        this.description = entity.getDescription();
        this.createdBy = entity.getCreatedBy();
        this.createdAt = entity.getCreatedAt();
        this.expiresAt = entity.getExpiresAt();
        this.used = entity.isUsed();
        this.usedAt = entity.getUsedAt();
        this.assignedDeviceId = entity.getAssignedDeviceId();
    }
}
