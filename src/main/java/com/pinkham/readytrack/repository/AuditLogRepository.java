package com.pinkham.readytrack.repository;

import com.pinkham.readytrack.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
