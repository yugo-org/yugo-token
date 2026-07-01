package com.yugo.token.service;

import com.yugo.token.dto.request.MifareProvisionRequest;
import com.yugo.token.dto.response.MifareCardResponse;
import com.yugo.token.model.MifareCard;
import com.yugo.token.repository.MifareCardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MifareService {

    private final MifareCardRepository mifareCardRepository;

    @Value("${app.jwt.secret}")
    private String hmacSecret;

    @Transactional
    public MifareCardResponse provision(MifareProvisionRequest request, UUID issuedBy) {
        if (mifareCardRepository.existsByCardUid(request.getCardUid())) {
            throw new IllegalArgumentException("Card UID already registered: " + request.getCardUid());
        }
        if (mifareCardRepository.existsByUserId(request.getUserId())) {
            throw new IllegalArgumentException("User already has a MIFARE card");
        }

        String hmac = computeHmac(request.getUserId(), request.getCardSerial());

        MifareCard card = MifareCard.builder()
                .cardUid(request.getCardUid().toUpperCase())
                .userId(request.getUserId())
                .cardSerial(request.getCardSerial())
                .hmacHex(hmac)
                .issuedBy(issuedBy)
                .note(request.getNote())
                .build();

        mifareCardRepository.save(card);
        log.info("MIFARE card {} provisioned for user {} by {}", card.getCardUid(), card.getUserId(), issuedBy);
        return toResponse(card);
    }

    @Transactional
    public MifareCardResponse revoke(String cardUid, UUID revokedBy) {
        MifareCard card = mifareCardRepository.findById(cardUid.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Card not found: " + cardUid));
        if (!card.isActive()) {
            throw new IllegalStateException("Card already revoked");
        }
        card.setActive(false);
        card.setRevokedAt(Instant.now());
        mifareCardRepository.save(card);
        log.info("MIFARE card {} revoked by {}", cardUid, revokedBy);
        return toResponse(card);
    }

    public MifareCardResponse getByUser(UUID userId) {
        return mifareCardRepository.findByUserId(userId)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("No MIFARE card for user: " + userId));
    }

    public Page<MifareCardResponse> list(Pageable pageable) {
        return mifareCardRepository.findAll(pageable).map(this::toResponse);
    }

    private String computeHmac(UUID userId, int cardSerial) {
        try {
            String payload = userId.toString() + ":" + cardSerial;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception e) {
            throw new RuntimeException("HMAC computation failed", e);
        }
    }

    private MifareCardResponse toResponse(MifareCard card) {
        return MifareCardResponse.builder()
                .cardUid(card.getCardUid())
                .userId(card.getUserId())
                .cardSerial(card.getCardSerial())
                .hmacHex(card.getHmacHex())
                .active(card.isActive())
                .issuedAt(card.getIssuedAt())
                .revokedAt(card.getRevokedAt())
                .issuedBy(card.getIssuedBy())
                .note(card.getNote())
                .build();
    }
}
