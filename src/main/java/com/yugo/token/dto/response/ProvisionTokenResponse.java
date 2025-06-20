package com.yugo.token.dto.response;

import com.yugo.token.model.ProvisionToken;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class ProvisionTokenResponse {

    private UUID token;
    private String description;
    private UUID createdBy;
    private Instant createdAt;
    private Instant expiresAt;
    private boolean used;
    private Instant usedAt;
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
