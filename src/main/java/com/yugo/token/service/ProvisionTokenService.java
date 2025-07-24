package com.yugo.token.service;

import com.yugo.token.dto.request.ProvisionTokenCreateRequest;
import com.yugo.token.model.ProvisionToken;
import com.yugo.token.repository.ProvisionTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProvisionTokenService {

    private final ProvisionTokenRepository repository;

    public ProvisionToken createProvisionToken(ProvisionTokenCreateRequest request) {
        ProvisionToken token = ProvisionToken.builder()
                .token(UUID.randomUUID())
                .description(request.getDescription())
                .expiresAt(request.getExpiresAt())
                .createdBy(request.getAdminId()) // Assuming adminId is set in the request
                .used(false)
                .createdAt(Instant.now())
                .createdBy(request.getAdminId())
                .build();

        return repository.save(token);
    }

    public ProvisionToken getProvisionToken(UUID token) {
        return repository.findById(token)
                .orElseThrow(() -> new IllegalArgumentException("Provision token not found: " + token));
    }

    public ProvisionToken markAsUsed(UUID token, String assignedDeviceId) {
        ProvisionToken provisionToken = getProvisionToken(token);

        if (provisionToken.isUsed()) {
            throw new IllegalStateException("Provision token already used");
        }

        provisionToken.setUsed(true);
        provisionToken.setUsedAt(Instant.now());
        provisionToken.setAssignedDeviceId(UUID.fromString(assignedDeviceId));

        return repository.save(provisionToken);
    }

    public List<ProvisionToken> getAllProvisionTokens() {
        return repository.findAll();
    }
}
