package com.yugo.token.controller;

import com.yugo.token.dto.response.QrCodeResponse;
import com.yugo.token.dto.response.TokenResponse;
import com.yugo.token.service.QrTokenService;
import com.yugo.token.service.TokenService;
import com.yugo.token.util.QrCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.UUID;

@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
public class QrCodeController {

    private final QrTokenService qrTokenService;
    private final QrCodeGenerator qrCodeGenerator;

//    @GetMapping("/generate")
//    public ResponseEntity<QrCodeResponse> generateQrToken(
//            @RequestParam("user_id") String userIdStr) {
//
//            UUID userId = UUID.fromString(userIdStr);
//            String token = qrTokenService.generateQrToken(userId);
//        String response = qrCodeGenerator.generateBase64QrCode(token);
//            return ResponseEntity.ok(response);
//    }
}
