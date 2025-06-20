package com.yugo.token.controller;

import com.yugo.token.dto.RevokeTokenRequest;
import com.yugo.token.dto.TokenGenerateRequest;
import com.yugo.token.dto.TokenResponse;
import com.yugo.token.dto.TokenRequest;
import com.yugo.token.service.RevocationService;
import com.yugo.token.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/tokens")
@RequiredArgsConstructor
public class TokenController {

    private final TokenService tokenService;
    private final RevocationService revocationService;
    private final RedisTemplate<String, String> redisTemplate;

    @PostMapping("/generate")
    public ResponseEntity<TokenResponse> generateTapToken(@Valid @RequestBody TokenGenerateRequest request) {
        try {
            // Use high-level service, no manual device fetch or signing here
            String token = tokenService.generateToken(request.getUserId(), request.getDeviceId(), 180);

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


    @PostMapping("/validate")
    public ResponseEntity<TokenResponse> validateToken(@RequestBody TokenRequest request) {
        UUID userId = tokenService.validateToken(request.getToken(), request.getDeviceId());
        return ResponseEntity.ok(new TokenResponse(userId, "Token Validated Successfully", System.currentTimeMillis()));
    }


    @PostMapping("/revoke")
    public ResponseEntity<String> revokeToken(@RequestBody RevokeTokenRequest request) {
        revocationService.revokeToken(request.getToken(), request.getUserId(), request.getDeviceId(), null, null);
        return ResponseEntity.ok("Token revoked successfully.");
    }

//    @GetMapping("/qr/{userId}")
//    public ResponseEntity<String> getQrCode(@PathVariable UUID userId) {
//        String qrCode = tokenService.generateQrCode(userId);
//        return ResponseEntity.ok(qrCode);
//    }



    @GetMapping("/debug/redis/nonce")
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

}
