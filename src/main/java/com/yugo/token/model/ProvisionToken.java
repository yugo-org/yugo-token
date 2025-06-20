package com.yugo.token.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "device_provision_tokens")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ProvisionToken {

    @Id
    @Column(name = "token", nullable = false, updatable = false)
    private UUID token;

    private String description;

    @Column(name = "created_by", columnDefinition = "uuid")
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean used = false;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(name = "assigned_device_id")
    private UUID assignedDeviceId;
}
