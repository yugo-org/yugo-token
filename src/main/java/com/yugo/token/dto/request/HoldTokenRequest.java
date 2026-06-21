package com.yugo.token.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class HoldTokenRequest {
    @NotNull
    private UUID userId;
    @NotNull
    private UUID holdId;
    @NotNull
    @Min(1)
    private BigDecimal lockedAmount;
    private int validityHours = 24;
}
