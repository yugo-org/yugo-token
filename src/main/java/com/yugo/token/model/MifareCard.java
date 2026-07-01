package com.yugo.token.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "mifare_cards",
       uniqueConstraints = @UniqueConstraint(columnNames = "user_id"))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MifareCard {

    @Id
    @Column(name = "card_uid", nullable = false, length = 20)
    private String cardUid;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "card_serial", nullable = false)
    private Integer cardSerial;

    @Column(name = "hmac_hex", nullable = false, length = 64)
    private String hmacHex;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "issued_at", updatable = false)
    private Instant issuedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "issued_by")
    private UUID issuedBy;

    @Column(length = 100)
    private String note;
}
