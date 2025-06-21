package com.yugo.token.controller;

import com.yugo.token.service.QrTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/qr/token")
@RequiredArgsConstructor
public class QrTokenController {

    private final QrTokenService qrTokenService;

    @PostMapping("/generate")
    public ResponseEntity<Map<String, String>> generate(@RequestParam UUID userId) {
        String token = qrTokenService.generateQrToken(userId, "entry", 180);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, String>> validate(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        UUID uid = qrTokenService.validateQrToken(token);
        return ResponseEntity.ok(Map.of("status", "valid", "userId", uid.toString()));
    }
}
