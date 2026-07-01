package com.yugo.token.controller;

import com.yugo.token.dto.request.MifareProvisionRequest;
import com.yugo.token.dto.response.MifareCardResponse;
import com.yugo.token.service.MifareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/token/provision/mifare")
@RequiredArgsConstructor
@Tag(name = "MIFARE Cards", description = "Physical MIFARE card provisioning for passengers without NFC-capable phones.")
public class MifareController {

    private final MifareService mifareService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Provision a MIFARE card",
        description = "Links a MIFARE card UID to a registered user. Computes HMAC-SHA256 of (userId:cardSerial) for offline validation. One card per user.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public MifareCardResponse provision(
            @Valid @RequestBody MifareProvisionRequest request,
            @RequestHeader("X-User-Id") UUID adminId) {
        return mifareService.provision(request, adminId);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "List all MIFARE cards",
        description = "Paginated list of provisioned cards. ADMIN only.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Page<MifareCardResponse> list(
            @PageableDefault(size = 20, sort = "issuedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return mifareService.list(pageable);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Get card for user",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public MifareCardResponse getByUser(@PathVariable UUID userId) {
        return mifareService.getByUser(userId);
    }

    @DeleteMapping("/{cardUid}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Revoke a MIFARE card",
        description = "Marks card inactive. Card will be rejected by conductor devices after next revocation sync.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public MifareCardResponse revoke(
            @PathVariable String cardUid,
            @RequestHeader("X-User-Id") UUID adminId) {
        return mifareService.revoke(cardUid, adminId);
    }
}
