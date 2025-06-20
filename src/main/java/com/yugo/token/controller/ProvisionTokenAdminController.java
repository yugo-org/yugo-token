package com.yugo.token.controller;

import com.yugo.token.service.ProvisionTokenService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yugo.token.dto.ProvisionTokenCreateRequest;
import com.yugo.token.dto.ProvisionTokenResponse;
import com.yugo.token.model.ProvisionToken;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import java.util.UUID;

@RestController
@RequestMapping("/api/devices/admin/provision-tokens")
@RequiredArgsConstructor
public class ProvisionTokenAdminController {

    private final ProvisionTokenService provisionTokenService;
    // Create a new provisioning token (ADMIN or OPERATOR only)
//    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')") //testing
    @PostMapping
    public ResponseEntity<ProvisionTokenResponse> createProvisionToken(
            @Valid @RequestBody ProvisionTokenCreateRequest request){

        ProvisionToken token = provisionTokenService.createProvisionToken(request);
        return ResponseEntity.ok(new ProvisionTokenResponse(token));
    }

    // Get provisioning token details by token UUID
//    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    @GetMapping("/{token}")
    public ResponseEntity<ProvisionTokenResponse> getProvisionToken(@PathVariable UUID token) {
        ProvisionToken provisionToken = provisionTokenService.getProvisionToken(token);
        return ResponseEntity.ok(new ProvisionTokenResponse(provisionToken));
    }

    // Mark provisioning token as used and assign to device
//    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    @PatchMapping("/{token}/mark-used")
    public ResponseEntity<ProvisionTokenResponse> markTokenAsUsed(
            @PathVariable UUID token,
            @RequestParam String assignedDeviceId) {

        ProvisionToken updatedToken = provisionTokenService.markAsUsed(token, assignedDeviceId);
        return ResponseEntity.ok(new ProvisionTokenResponse(updatedToken));
    }
}
