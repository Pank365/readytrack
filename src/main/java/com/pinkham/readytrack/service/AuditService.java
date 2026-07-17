package com.pinkham.readytrack.service;

import com.pinkham.readytrack.model.AuditLog;
import com.pinkham.readytrack.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Every security-relevant action in the system goes through here.
 * Rows are insert-only - nothing in this service ever updates or
 * deletes an existing AuditLog row. That's what makes it a real
 * audit trail rather than just another table.
 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void record(String actorUsername, String action, String targetType, String targetId, String detail) {
        AuditLog log = AuditLog.builder()
                .timestamp(Instant.now())
                .actorUsername(actorUsername)
                .action(action)
                .targetType(targetType)
                .targetId(targetId)
                .detail(detail)
                .build();

        auditLogRepository.save(log);
    }
}
