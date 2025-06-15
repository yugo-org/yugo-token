package com.yugo.token.model;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tap_devices", indexes = {
        @Index(name = "idx_tap_devices_location", columnList = "location"),
        @Index(name = "idx_tap_devices_active", columnList = "is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TapDevice {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "device_id", unique = true, nullable = false)
    private String deviceId;

    @Column(name = "device_name")
    private String deviceName;

    @Column(name = "location", columnDefinition = "geography(POINT,4326)", nullable = false)
    private Point location;

    @Column(name = "public_key", nullable = false, columnDefinition = "TEXT")
    private String publicKey;

    @Column(name = "curve_type", nullable = false)
    private String curveType = "P-256";

    @Column(name = "key_version", nullable = false)
    private int keyVersion = 1;

    @Column(name = "hsm_key_identifier")
    private String hsmKeyIdentifier;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;


    // Transient field for mock private key, not persisted in DB
    @Transient
    private String privateKeyPem;


}
