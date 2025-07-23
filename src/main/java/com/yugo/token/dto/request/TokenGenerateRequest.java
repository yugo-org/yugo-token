package com.yugo.token.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenGenerateRequest {

    @Schema(description = "Unique ID of the user", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
    @NotNull(message = "User ID cannot be null")
    private UUID userId;

    @Schema(description = "Device ID for which the token is generated", required = true, example = "123e4567-e89b-12d3-a456-426614174001")
    @NotNull(message = "Device ID cannot be blank")
    private UUID deviceId;

    // privateKeyPem usually NOT here for prod! IT will locally be satroed in the tapping device
    @Schema(description = "Private key in PEM format for signing the token, should not be here in prod", required = true)
//    @NotBlank
    private String privateKeyPem;

    @Schema(description = "Validity period of the token in seconds", example = "300")
    private long validityInSeconds = 300; // default 5 minutes

    @Schema(description = "Source of the token generation request, e.g., 'NFC','QR'", example = "QR")
    private String source = "NFC"; // default NFC, can be QR or other sources




}
