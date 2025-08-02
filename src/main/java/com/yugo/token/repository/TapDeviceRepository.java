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
    //by string deviceId ( tap-device-12345 )
    Optional<TapDevice> findByDeviceId(String deviceId);

    boolean existsByDeviceId(String deviceId);


    TapDevice findByVehicleId(UUID vehicleId);
}