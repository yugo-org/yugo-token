package com.yugo.token.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceRegisterResponse {
    private String deviceId;
    private String publicKey;
    private String curveType;
    private boolean isActive;
    private String statusMessage;

//    // Smart addition - QR code generation URL
//    private String qrCodeUrl;
}