package com.yugo.token.controller;

import com.yugo.token.dto.request.HoldTokenRequest;
import com.yugo.token.dto.response.HoldTokenResponse;
import com.yugo.token.service.HoldTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/api/token/hold")
@RequiredArgsConstructor
@Tag(name = "Hold Token", description = "ECDSA-signed offline hold tokens for passenger-first offline boarding.")
public class HoldTokenController {

    private final HoldTokenService holdTokenService;

    @PostMapping("/generate")
    @Operation(
        summary = "Generate hold token",
        description = """
            Called internally by yugo-wallet after a travel hold is created.
            Returns an ECDSA P-256 signed JWT containing holdId and lockedAmount.
            The conductor device verifies this signature offline without any backend call.
            """
    )
    @ResponseStatus(HttpStatus.CREATED)
    public HoldTokenResponse generateHoldToken(@Valid @RequestBody HoldTokenRequest request) {
        String token = holdTokenService.generateHoldToken(
                request.getUserId(),
                request.getHoldId(),
                request.getLockedAmount(),
                request.getValidityHours()
        );
        long exp = Instant.now().plus(request.getValidityHours(), ChronoUnit.HOURS).getEpochSecond();
        return HoldTokenResponse.builder()
                .token(token)
                .expiresAt(exp)
                .build();
    }

    @PostMapping("/verify")
    @Operation(
        summary = "Verify a ticket token",
        description = """
            Verifies an ECDSA-signed ticket (HOLD) token and returns its claims.
            Called by yugo-trip when a conductor scans a passenger's offline ticket —
            the passenger may have been offline for days, the operator is online.
            A ticket is presented repeatedly until its value is spent, so there is no
            one-time replay check; the hold draw-down bounds usage.
            """
    )
    public com.yugo.token.dto.response.HoldTokenClaims verifyHoldToken(
            @RequestBody java.util.Map<String, String> body) {
        return holdTokenService.verifyHoldToken(body.get("token"));
    }
}
