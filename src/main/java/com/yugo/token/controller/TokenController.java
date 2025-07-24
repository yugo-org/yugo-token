package com.yugo.token.controller;

import com.yugo.common.dto.token.AuditLogDTO;
import com.yugo.common.dto.token.TokenDTO;
import com.yugo.common.dto.token.TokenRequest;
import com.yugo.common.dto.token.TokenResponse;
import com.yugo.token.dto.request.RevokeTokenRequest;
import com.yugo.token.dto.request.TokenGenerateRequest;
import com.yugo.token.model.UserToken;
import com.yugo.token.service.AuditService;
import com.yugo.token.service.CryptoService;
import com.yugo.token.service.RevocationService;
import com.yugo.token.service.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/token")
@RequiredArgsConstructor
public class TokenController {

    private final TokenService tokenService;
    private final RevocationService revocationService;
    private final RedisTemplate<String, String> redisTemplate;
    private final CryptoService cryptoService;
    private final AuditService auditService;


    @PostMapping("/generate")
    @Operation(
            summary = "Generate a new tap token",
            description = "Generates a new token for the given user and device.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Token generated successfully",
                            content = @Content(schema = @Schema(implementation = TokenResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid request or token generation failed"
                    )
            }
    )
    public ResponseEntity<TokenResponse> generateToken(@Valid @RequestBody TokenGenerateRequest request) {
        try {
            // Use high-level service, no manual device fetch or signing here
            String token = tokenService.generateToken(request.getUserId(), request.getDeviceId(), 180,request.getSource());

            return ResponseEntity.ok(new TokenResponse(
                    request.getUserId(),
                    token,
                    System.currentTimeMillis()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new TokenResponse(
                    null,
                    "Token generation failed: " + e.getMessage(),
                    System.currentTimeMillis()
            ));
        }
    }


    @PostMapping(value = "/validate", produces = "application/json")
    @Operation(
            summary = "Validate a token",
            description = "Validates the provided token for the given device.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Token validated successfully",
                            content = @Content(schema = @Schema(implementation = TokenResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid token or request"
                    )
            }
    )
    public ResponseEntity<TokenResponse> validateToken(@RequestBody TokenRequest request) {
        UUID userId = tokenService.validateToken(request.getToken(), request.getDeviceId());
        return ResponseEntity.ok(new TokenResponse(userId, "Token Validated Successfully", System.currentTimeMillis()));
    }


    @PostMapping("/revoke")
    @Operation(
            summary = "Revoke a token",
            description = "Revokes the specified token for a user and device.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Token revoked successfully"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid request"
                    )
            }
    )
    public ResponseEntity<String> revokeToken(@RequestBody RevokeTokenRequest request) {
        revocationService.revokeToken(request.getToken(), request.getUserId(), request.getDeviceId(), null, null);
        return ResponseEntity.ok("Token revoked successfully.");
    }


    @GetMapping("/debug/redis/nonce")
    @Operation(
            summary = "Check nonce in Redis",
            description = "Checks if a nonce exists in Redis for the given JTI.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Nonce check result"
                    )
            }
    )
    public ResponseEntity<?> checkNonce(@RequestParam String jti) {
        String key = "token_nonce:" + jti;
        String value = redisTemplate.opsForValue().get(key);
        if(value != null) {
            value = "Nonce exists: " + value;
        } else {
            value = "Nonce not found for JTI: " + jti;
        }
        return ResponseEntity.ok(Map.of("value", value));
    }

    @GetMapping("/actuator/health")
    @Operation(
            summary = "Health check endpoint",
            description = "Checks the health of the token service.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Service is healthy"
                    )
            }
    )
    public ResponseEntity<String> healthCheck() {
        // This endpoint duplicates the default Spring Boot Actuator health endpoint.
        // It is recommended to remove this method and use the built-in /actuator/health endpoint instead.
        return ResponseEntity.status(410).body("Deprecated: Use /actuator/health (Spring Boot Actuator) instead.");
    }

    @GetMapping
    @Operation(
            summary = "Get all tokens",
            description = "Retrieves all tokens from the token service.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Tokens retrieved successfully"
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Internal server error"
                    )
            }
    )
    public ResponseEntity<List<TokenDTO>> getAllTokens() {
        List<UserToken> tokens = tokenService.getAllTokens();
        List<TokenDTO> tokenDTOs = tokens.stream()
                .map(token -> new TokenDTO(
                        token.getId(),
                        token.getUserId(),
                        token.getTokenHash(),
                        token.getNonce(),
                        token.getDeviceId(),
                        token.getIssuedAt(),
                        token.getExpiresAt(),
                        token.getCreatedAt()
                ))
                .toList();
        return ResponseEntity.ok(tokenDTOs);
    }



    @GetMapping("/audit-logs")
    @Operation(
            summary = "Get audit logs",
            description = "Retrieves audit logs for token operations.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Audit logs retrieved successfully"
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Internal server error"
                    )
            }
    )
    public ResponseEntity<List<AuditLogDTO>> getAuditLogs() {
        List<AuditLogDTO> auditLogs = auditService.getAllAuditLogs();
        return ResponseEntity.ok(auditLogs);
    }



//    @GetMapping("/get-keys")
//    public ResponseEntity<String> getKeys() {
//        KeyPair keyPair = cryptoService.generateEcdsaKeyPair("secp256r1");
//        return ResponseEntity.ok("Private Key: " + keyPair.getPrivate().toString() + "\nPublic Key: " + keyPair.getPublic().toString());
//    }

}
