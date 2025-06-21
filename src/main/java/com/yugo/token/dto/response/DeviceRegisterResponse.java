package com.yugo.token.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceRegisterResponse {


    @Schema(description = "Unique ID of the registered device", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
    private String deviceId;

    @Schema(description = "Public key of the device in PEM format", required = true)
    private String publicKey;

    @Schema(description = "Curve type used for key generation", required = true, example = "secp256r1")
    private String curveType;

    @Schema(description = "Indicates if the device is active", required = true)
    private boolean isActive;

    @Schema(description = "Status message about the registration result")
    private String statusMessage;

//    // Smart addition - QR code generation URL
//    private String qrCodeUrl;
}