package com.yugo.token.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TripTokenResponse {
    @Schema(description = "Signed trip token to be used for tap-out", required = true)
    private String token;

    @Schema(description = "Unique identifier for the trip", required = true)
    private String tripId;

    @Schema(description = "UUID of the user associated with the trip", required = true, format = "uuid")
    private String userId;

    @Schema(description = "Validity duration of the token in seconds", required = true, example = "3600")
    private long validityInSeconds;
    // Additional fields can be added as needed
}
