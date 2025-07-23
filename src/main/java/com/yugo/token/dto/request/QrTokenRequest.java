package com.yugo.token.dto.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QrTokenRequest {
    @Schema(description = "Unique ID of the device", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
    @NotBlank(message = "UserId must not be blank")
    private UUID userId;

    @Schema(description = "Purpose of the QR token", example = "tap in ")
    private String purpose;


}
