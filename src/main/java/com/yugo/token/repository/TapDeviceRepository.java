package com.yugo.token.repository;

import com.yugo.token.model.TapDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Repository
public interface TapDeviceRepository extends JpaRepository<TapDevice, UUID> {
    Optional<TapDevice> findByDeviceId(String deviceId);

    @Query(value = """
        SELECT * FROM tap_devices
        WHERE ST_DWithin(
            location,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326),
            :radius
        ) AND is_active = true
        """, nativeQuery = true)
    List<TapDevice> findActiveDevicesNearLocation(
            @Param("lat") double latitude,
            @Param("lng") double longitude,
            @Param("radius") int radiusMeters);
}
