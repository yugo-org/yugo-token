package com.yugo.token.controller;

import com.yugo.token.dto.DeviceRegisterRequest;
import com.yugo.token.dto.DeviceRegisterResponse;
import com.yugo.token.model.TapDevice;
import com.yugo.token.service.DeviceService;
import com.yugo.token.util.DeviceHealthChecker;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final StringRedisTemplate redisTemplate;
    private final DeviceHealthChecker deviceHealthChecker;

    @PostMapping("/register")
    public ResponseEntity<DeviceRegisterResponse> registerDevice(@Valid @RequestBody DeviceRegisterRequest request) {
        var device = deviceService.registerDevice(request);
        return ResponseEntity.ok(new DeviceRegisterResponse(
                device.getDeviceId(),
                device.getPublicKey(),
                device.getCurveType(),
                device.isActive(),
                device.getStatusMessage()
        ));
    }

    @GetMapping("/{deviceId}")
    public ResponseEntity<DeviceRegisterResponse> getDevice(@PathVariable String deviceId) {
        TapDevice device = deviceService.getDeviceById(deviceId);
        return ResponseEntity.ok(new DeviceRegisterResponse(
                device.getDeviceId(),
                device.getPublicKey(),
                device.getCurveType(),
                device.isActive(),
                "Device is active"
        ));
    }
    @DeleteMapping("/{deviceId}")
//    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    public ResponseEntity<String> deleteDevice(@PathVariable String deviceId) {
        boolean deleted = deviceService.deleteDevice(deviceId);
        if (deleted) {
            return ResponseEntity.ok("Device deleted successfully.");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{deviceId}/health")
    public ResponseEntity<String> getDeviceHealth(@PathVariable String deviceId) {
        TapDevice device = deviceService.getDeviceById(deviceId);
        String health = deviceHealthChecker.checkDeviceHealth(device);
        return ResponseEntity.ok(health);
    }
    // Endpoint to get the private key of a device only for internal use
//    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    @GetMapping("/internal/device/{deviceId}/private-key")
    public ResponseEntity<String> getPrivateKey(@PathVariable String deviceId) {
        String key = redisTemplate.opsForValue().get("device:privateKey:" + deviceId);

        if (key == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(key);
    }

}