package com.yugo.token.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class MifareProvisionRequest {
    @NotNull
    private UUID userId;

    @NotBlank
    @Pattern(regexp = "^[0-9A-Fa-f]{8,20}$", message = "cardUid must be 4-10 hex bytes (e.g. A1B2C3D4)")
    private String cardUid;

    @NotNull
    private Integer cardSerial;

    @Size(max = 100)
    private String note;
}
