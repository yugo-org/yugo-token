package com.yugo.token.controller;

import com.yugo.token.dto.response.TripTokenResponse;
import com.yugo.token.service.QrTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.yugo.token.dto.response.QrTokenResponse;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/token/qr")
@RequiredArgsConstructor
public class QrTokenController {

    private final QrTokenService qrTokenService;

    @Operation(summary = "Generate QR token for authenticated user",
            responses = {
                    @ApiResponse(responseCode = "200", description = "QR token generated successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = QrTokenResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized")
            })
    @PostMapping("/generate")
    public ResponseEntity<Map<String, String>> generate(
            @RequestHeader("X-User-Id") UUID userId) {
        // The passenger is the authenticated caller — take the id from the gateway
        // header, never a spoofable request param.
        // 5 minutes: long enough to board a crowded bus, short enough to limit replay.
        String token = qrTokenService.generateQrToken(userId, "entry", 300);
        return ResponseEntity.ok(Map.of("token", token));
    }



    @Operation(summary = "Validate scanned QR token and issue trip token",
            responses = {
                    @ApiResponse(responseCode = "200", description = "QR token validated, trip token issued",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = TripTokenResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized or invalid token"),
                    @ApiResponse(responseCode = "400", description = "Bad request")
            })
    @PostMapping("/validate")
    public ResponseEntity<Map<String, String>> validate(@RequestBody Map<String, String> body) {
        System.out.println("Validating QR token: " + body);
        String token = body.get("token");
        UUID uid = qrTokenService.validateQrToken(token);
        return ResponseEntity.ok(Map.of("status", "valid", "userId", uid.toString()));
    }

}
