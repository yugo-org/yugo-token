package com.yugo.token.dto.request;


import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QrGenerationRequest {
    private String deviceId;
    private String userId; // UUID as String for simplicity in JSON
    private String privateKeyPem; // PEM format of the private key
    private long validityInSeconds = 300; // default 5 minutes

    // Additional fields can be added as needed
}
