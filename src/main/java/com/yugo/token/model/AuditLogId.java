package com.yugo.token.model;

import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogId implements Serializable {
    private UUID id;
    private Instant occurredAt;
}
