package com.yugo.token.controller;

import com.yugo.token.dto.DeviceRegisterRequest;
import com.yugo.token.dto.DeviceResponse;
import com.yugo.token.model.TapDevice;
import com.yugo.token.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final StringRedisTemplate redisTemplate;


    @PostMapping("/register")
    public ResponseEntity<DeviceResponse> registerDevice(@Valid @RequestBody DeviceRegisterRequest request) {
        var device = deviceService.registerDevice(request);
        return ResponseEntity.ok(new DeviceResponse(
                device.getDeviceId(),
                device.getPublicKey(),
                device.getCurveType(),
                device.isActive(),
                device.getStatusMessage()
        ));
    }

    @GetMapping("/{deviceId}")
    public ResponseEntity<DeviceResponse> getDevice(@PathVariable String deviceId) {
        TapDevice device = deviceService.getDeviceById(deviceId);
        return ResponseEntity.ok(new DeviceResponse(
                device.getDeviceId(),
                device.getPublicKey(),
                device.getCurveType(),
                device.isActive(),
                "Device is active"
        ));
    }


    @GetMapping("/internal/device/{deviceId}/private-key")
    public ResponseEntity<String> getPrivateKey(@PathVariable String deviceId) {
        String key = redisTemplate.opsForValue().get("device:privateKey:" + deviceId);

        if (key == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(key);
    }

}