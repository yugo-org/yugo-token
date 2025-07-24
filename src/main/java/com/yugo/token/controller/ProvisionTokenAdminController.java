package com.yugo.token.controller;

import com.yugo.token.service.ProvisionTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yugo.token.dto.request.ProvisionTokenCreateRequest;
import com.yugo.token.dto.response.ProvisionTokenResponse;
import com.yugo.token.model.ProvisionToken;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices/admin/provision-tokens")
@RequiredArgsConstructor
public class ProvisionTokenAdminController {

    private final ProvisionTokenService provisionTokenService;
    // Create a new provisioning token (ADMIN or OPERATOR only)
//    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')") //testing

    @GetMapping("/hello")
    @Operation(summary = "Test endpoint", description = "A simple test endpoint to check if the service is running.")
    public String hello() {
        return "Hello from ProvisionTokenAdminController!";
    }


    @GetMapping
    @Operation(
            summary = "Get all provisioning tokens",
            description = "Retrieves a list of all provisioning tokens. Only accessible by ADMIN or OPERATOR roles.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "List of provisioning tokens",
                            content = @Content(schema = @Schema(implementation = ProvisionTokenResponse.class))
                    )
            }
    )
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProvisionTokenResponse> getAllProvisionTokens() {
        List<ProvisionToken> tokens = provisionTokenService.getAllProvisionTokens();
        return tokens.stream()
                .map(ProvisionTokenResponse::new)
                .toList();
    }



    @PostMapping("/new")
    @Operation(
            summary = "Create a new provisioning token",
            description = "Creates a new provisioning token. Only accessible by ADMIN or OPERATOR roles.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Provisioning token created successfully",
                            content = @Content(schema = @Schema(implementation = ProvisionTokenResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid request"
                    )
            }
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProvisionTokenResponse> createProvisionToken(
            @Valid @RequestBody ProvisionTokenCreateRequest request){

        ProvisionToken token = provisionTokenService.createProvisionToken(request);
        return ResponseEntity.ok(new ProvisionTokenResponse(token));
    }

    // Get provisioning token details by token UUID
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    @GetMapping("/{token}")
    @Operation(
            summary = "Get provisioning token details",
            description = "Retrieves details of a provisioning token by its UUID.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Provisioning token details",
                            content = @Content(schema = @Schema(implementation = ProvisionTokenResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Token not found"
                    )
            }
    )
    public ResponseEntity<ProvisionTokenResponse> getProvisionToken(@PathVariable UUID token) {
        ProvisionToken provisionToken = provisionTokenService.getProvisionToken(token);
        return ResponseEntity.ok(new ProvisionTokenResponse(provisionToken));
    }

    // Mark provisioning token as used and assign to device
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    @PatchMapping("/{token}/mark-used")
    @Operation(
            summary = "Mark provisioning token as used",
            description = "Marks a provisioning token as used and assigns it to a device.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Provisioning token marked as used",
                            content = @Content(schema = @Schema(implementation = ProvisionTokenResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid request"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Token not found"
                    )
            }
    )
    public ResponseEntity<ProvisionTokenResponse> markTokenAsUsed(
            @PathVariable UUID token,
            @RequestParam String assignedDeviceId) {

        ProvisionToken updatedToken = provisionTokenService.markAsUsed(token, assignedDeviceId);
        return ResponseEntity.ok(new ProvisionTokenResponse(updatedToken));
    }
}
