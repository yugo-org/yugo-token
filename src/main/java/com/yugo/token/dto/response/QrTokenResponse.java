package com.yugo.token.dto.response;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class QrTokenResponse {

    @Schema(description = "Unique identifier for the QR token", required = true, format = "uuid")
    private String token;

}
