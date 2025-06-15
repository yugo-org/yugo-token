package com.yugo.token.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeviceRegisterRequest {
    @NotBlank(message = "Device ID cannot be blank")
    private String deviceId;

    private String deviceName;

//    @NotBlank(message = "Public key cannot be blank") but should be included in the real request, now it is mock hence ignored
    private String publicKey;

    private String privateKeyPem; // for mocking purposes

    @NotBlank(message = "Curve type cannot be blank")
    private String curveType;

    @NotNull(message = "Latitude cannot be null")
    private double latitude;

    @NotNull(message = "Longitude cannot be null")
    private double longitude;
}
