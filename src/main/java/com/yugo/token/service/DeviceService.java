package com.yugo.token.service;

import com.yugo.token.dto.request.DeviceRegisterRequest;
import com.yugo.token.dto.response.DeviceRegisterResponse;
import com.yugo.token.exception.DeviceAlreadyExistsException;
import com.yugo.token.exception.DeviceNotFoundException;
import com.yugo.token.model.ProvisionToken;
import com.yugo.token.model.TapDevice;
import com.yugo.token.repository.ProvisionTokenRepository;
import com.yugo.token.repository.TapDeviceRepository;
import com.yugo.token.util.GeoUtils;
import com.yugo.token.util.QrCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.KeyPair;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final TapDeviceRepository tapDeviceRepository;
    private final GeoUtils geoUtils;
    private final QrCodeGenerator qrCodeGenerator;

    private final CryptoService cryptoService; // for mock use case
    private final DeviceKeyStoreService deviceKeyStoreService;

    private final ProvisionTokenRepository provisionTokenRepository;

    @Transactional
    public DeviceRegisterResponse registerDevice(DeviceRegisterRequest request) {
        tapDeviceRepository.findByDeviceId(request.getDeviceId())
                .ifPresent(device -> {
                    throw new DeviceAlreadyExistsException("Device already registered");
                });
        //CONVERTING request.getProvisionToken() to UUID
        if (request.getProvisionToken() == null) {
            throw new IllegalArgumentException("Provisioning token is required");
        }

        UUID provisionTokenUuid = UUID.fromString(request.getProvisionToken());
        ProvisionToken token = provisionTokenRepository.findById(provisionTokenUuid)
                .orElseThrow(() -> new IllegalArgumentException("Invalid provisioning token"));

        if (token.isUsed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Provisioning token is expired or already used");
        }

        //for mock use case
        KeyPair keyPair = cryptoService.generateEcdsaKeyPair(request.getCurveType());
        String publicKeyPem = cryptoService.toPemFormat(keyPair.getPublic(), true);
        String privateKeyPem = cryptoService.toPemFormat(keyPair.getPrivate(), false);

// Store private key as plain text in Redis
        deviceKeyStoreService.storePrivateKey(request.getDeviceId(), privateKeyPem);

        TapDevice device = TapDevice.builder()
                .deviceId(request.getDeviceId())
                .deviceName(request.getDeviceName())
                .location(geoUtils.createPoint(request.getLatitude(), request.getLongitude()))
                .publicKey(publicKeyPem)
                .curveType(request.getCurveType())
                .isActive(true)
                .build();

        TapDevice savedDevice = tapDeviceRepository.save(device);

        token.setUsed(true);
        token.setUsedAt(Instant.now());
        token.setAssignedDeviceId(device.getId());
        provisionTokenRepository.save(token);


        return new DeviceRegisterResponse(
                savedDevice.getDeviceId(),
                savedDevice.getPublicKey(),
                savedDevice.getCurveType(),
                savedDevice.isActive(),
                "Device registered successfully"
        );
    }

    @Transactional(readOnly = true)
    public DeviceRegisterResponse getDeviceStatus(String deviceId) {
        TapDevice device = tapDeviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));

        return new DeviceRegisterResponse(
                device.getDeviceId(),
                device.getPublicKey(),
                device.getCurveType(),
                device.isActive(),
                "Device operational"
        );
    }

    @Transactional
    public TapDevice getDeviceById(String deviceId) {
        TapDevice device = tapDeviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));

//        // Smart QR code generation
//        String qrUrl = qrCodeGenerator.generateDeviceQr(
//                device.getDeviceId(),
//                device.getPublicKey()
//        );

        return device;
    }

    @Transactional
    public boolean deleteDevice(String deviceId) {
        TapDevice device = tapDeviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));

        // Remove private key from Redis
        deviceKeyStoreService.deletePrivateKey(deviceId);

        tapDeviceRepository.delete(device);
        return true;
    }
}