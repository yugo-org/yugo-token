package com.yugo.token.controller;

import com.yugo.token.dto.response.QrCodeResponse;
import com.yugo.token.service.QrKeyStorageService;
import com.yugo.token.util.QrTokenGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
public class QrCodeController {

    private final QrKeyStorageService qrKeyStorageService;
    private final QrTokenGenerator qrCodeGenerator;

    @GetMapping("/generate")
    public ResponseEntity<QrCodeResponse> generateQrToken(
            @RequestParam("user_id") String userIdStr) {

            UUID userId = UUID.fromString(userIdStr);
            String token = qrTokenService.generateQrToken(userId);
        String response = qrCodeGenerator.generateBase64QrCode(token);
            return ResponseEntity.ok(response);
    }
}
