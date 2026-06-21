package com.yugo.token.controller;

import com.yugo.common.dto.token.device.DeviceRegisterRequest;
import com.yugo.common.dto.token.device.DeviceRegisterResponse;
import com.yugo.common.dto.token.device.TapDeviceDTO;
import com.yugo.token.model.TapDevice;
import com.yugo.token.service.CryptoService;
import com.yugo.token.service.DeviceService;
import com.yugo.token.service.KeyStoreService;
import com.yugo.token.util.DeviceHealthChecker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.PrivateKey;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceHealthChecker deviceHealthChecker;
    private final KeyStoreService keyStoreService;
    private final CryptoService cryptoService;


    @GetMapping("/hello")
    @Operation(summary = "Test endpoint", description = "A simple test endpoint to check if the service is running.")
    public String hello() {
        return "Hello from DeviceController!";
    }

    @GetMapping
    @Operation(
            summary = "List all devices",
            description = "Retrieves a list of all registered devices.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "List of devices",
                            content = @Content(schema = @Schema(implementation = DeviceRegisterResponse.class))
                    )
            }
    )
    public List<TapDeviceDTO> getDevices() {
        List<TapDeviceDTO> devices = deviceService.getAllDevices();
        return devices;


    }

    @PostMapping("/register")
    @Operation(
            summary = "Register a new device",
            description = "Registers a new device and returns its details.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Device registered successfully",
                            content = @Content(schema = @Schema(implementation = DeviceRegisterResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid request"
                    )
            }
    )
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

    @GetMapping("/device/{deviceId}")
    @Operation(
            summary = "Get device details",
            description = "Retrieves details of a device by its ID.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Device details",
                            content = @Content(schema = @Schema(implementation = DeviceRegisterResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Device not found"
                    )
            }
    )
    public ResponseEntity<TapDeviceDTO> getDevice(@PathVariable String deviceId) {
        TapDevice device = deviceService.getDeviceByStringId(deviceId);

        TapDeviceDTO deviceDTO = TapDeviceDTO.builder()
                .id(device.getId())
                .deviceId(device.getDeviceId())
                .deviceName(device.getDeviceName())
                .vehicleId(device.getVehicleId())
                .publicKey(device.getPublicKey())
                .curveType(device.getCurveType())
                .keyVersion(device.getKeyVersion())
                .hsmKeyIdentifier(device.getHsmKeyIdentifier())
                .isActive(device.isActive())
                .createdAt(device.getCreatedAt())
                .updatedAt(device.getUpdatedAt())
                .build();

        return ResponseEntity.ok(deviceDTO);
    }


    @GetMapping("/{vehicleId}")
    @Operation(
            summary = "Get devices by vehicle ID",
            description = "Retrieves all devices associated with a specific vehicle ID.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "List of devices for the vehicle",
                            content = @Content(schema = @Schema(implementation = DeviceRegisterResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No devices found for the vehicle"
                    )
            }
    )
    public ResponseEntity<TapDeviceDTO> getDevicesByVehicleId(@PathVariable UUID vehicleId) {
        TapDeviceDTO devices = deviceService.getDevicesByVehicleId(vehicleId);
        if (devices == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(devices);
    }


    @DeleteMapping("/{deviceId}")
//    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    @Operation(
            summary = "Delete a device",
            description = "Deletes a device by its ID.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Device deleted successfully"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Device not found"
                    )
            }
    )
    public ResponseEntity<String> deleteDevice(@PathVariable UUID deviceId) {
        boolean deleted = deviceService.deleteDevice(deviceId);
        if (deleted) {
            return ResponseEntity.ok("Device deleted successfully.");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{deviceId}/health")
    @Operation(
            summary = "Get device health",
            description = "Checks and returns the health status of a device.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Device health status"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Device not found"
                    )
            }
    )
    public ResponseEntity<String> getDeviceHealth(@PathVariable UUID deviceId) {
        TapDevice device = deviceService.getDeviceById(deviceId);
        String health = deviceHealthChecker.checkDeviceHealth(device);
        return ResponseEntity.ok(health);
    }
    // Endpoint to get the private key of a device only for internal use
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    @GetMapping("/internal/device/{vehicleId}/private-key")
    @Operation(
            summary = "Get device private key (internal use)",
            description = "Retrieves the private key of a device. Internal use only.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Device private key"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Private key not found"
                    )
            }
    )
    public ResponseEntity<String> getPrivateKey(@PathVariable String deviceId) {


        PrivateKey privateKey = keyStoreService.getPrivateKey(deviceId);
        if (privateKey == null) {
            return ResponseEntity.notFound().build();
        }
        String privateKeyPem = cryptoService.toPemFormat(privateKey, false);
        return ResponseEntity.ok(privateKeyPem);
    }

}