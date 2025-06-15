package com.yugo.token.repository;

import com.yugo.token.model.TapDevice;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TapDeviceRepository extends JpaRepository<TapDevice, UUID> {

    Optional<TapDevice> findByDeviceId(String deviceId);

    boolean existsByDeviceId(String deviceId);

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



    @Query("SELECT d.deviceId FROM TapDevice d WHERE d.isActive = true")
    List<String> findAllActiveDeviceIds();
}