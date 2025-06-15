package com.yugo.token.repository;

import com.yugo.token.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    // Find audit logs by user ID, paginated or sorted by time
    List<AuditLog> findByUserIdOrderByOccurredAtDesc(UUID userId);

    // Find logs by event type and success status
    List<AuditLog> findByEventTypeAndSuccessOrderByOccurredAtDesc(String eventType, boolean success);

    // Find revoked tokens (for example)
    @Query(value = "SELECT * FROM audit_logs WHERE event_type = 'TOKEN_REVOKED' ORDER BY occurred_at DESC", nativeQuery = true)
    List<AuditLog> findRevokedTokens();

}
