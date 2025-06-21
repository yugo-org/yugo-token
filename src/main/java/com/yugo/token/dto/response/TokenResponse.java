package com.yugo.token.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {

    @Schema(description = "UUID of the user", required = true, format = "uuid")
    private UUID userId;

    @Schema(description = "Response message")
    private String message;

    @Schema(description = "Timestamp of the response in milliseconds since epoch", required = true, example = "1717430400000")
    private long timestamp = System.currentTimeMillis();


}
