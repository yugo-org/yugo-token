package com.yugo.token.controller;

import com.yugo.token.dto.TokenGenerateRequest;
import com.yugo.token.dto.TokenReponse;
import com.yugo.token.dto.TokenRequest;
import com.yugo.token.model.TapDevice;
import com.yugo.token.service.DeviceService;
import com.yugo.token.util.TokenGenerator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yugo.token.service.TokenService;

import java.util.UUID;

@RestController
@RequestMapping("/api/tokens")
@RequiredArgsConstructor
public class TokenController {
    private final TokenService tokenService;
    private final TokenGenerator tokenGenerator;
    private final DeviceService deviceService;

    @PostMapping("/validate")
    public ResponseEntity<TokenReponse> validateToken(@RequestBody TokenRequest request){
        UUID userId = tokenService.validateToken(request.getToken(), request.getDeviceId());
        return ResponseEntity.ok(new TokenReponse(userId, "Token Validated Successfully", System.currentTimeMillis()));
    }

    @PostMapping("/generate")
    public ResponseEntity<TokenReponse> generateTapToken(@Valid @RequestBody TokenGenerateRequest request) {
        try {
            TapDevice device = deviceService.getDeviceById(request.getDeviceId());

            // Mock use case: injecting the privateKeyPem (not from DB schema)
            device.setPrivateKeyPem(device.getPrivateKeyPem());

            String token = tokenGenerator.generateToken(device, request.getUserId(), 180);

            return ResponseEntity.ok(new TokenReponse(
                    request.getUserId(),
                    token,
                    System.currentTimeMillis()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new TokenReponse(
                    null,
                    "Token generation failed: " + e.getMessage(),
                    System.currentTimeMillis()
            ));
        }
    }}
