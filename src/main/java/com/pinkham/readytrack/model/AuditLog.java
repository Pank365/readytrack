package com.pinkham.readytrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Append-only audit trail. Rows are never updated or deleted - only
 * inserted. This is what makes status changes and access accountable,
 * which is the whole point of an "audit-grade" system.
 */
@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private String actorUsername;

    @Column(nullable = false)
    private String action; // e.g. "EQUIPMENT_STATUS_CHANGE", "LOGIN_SUCCESS", "LOGIN_FAILURE"

    @Column(nullable = false)
    private String targetType; // e.g. "Equipment"

    private String targetId;

    @Column(length = 2000)
    private String detail;
}
