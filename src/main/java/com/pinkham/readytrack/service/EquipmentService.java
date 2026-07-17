package com.pinkham.readytrack.service;

import com.pinkham.readytrack.dto.EquipmentResponse;
import com.pinkham.readytrack.dto.StatusUpdateRequest;
import com.pinkham.readytrack.exception.InvalidStatusTransitionException;
import com.pinkham.readytrack.exception.ResourceNotFoundException;
import com.pinkham.readytrack.model.*;
import com.pinkham.readytrack.repository.EquipmentRepository;
import com.pinkham.readytrack.repository.MaintenanceEventRepository;
import com.pinkham.readytrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Business logic for equipment readiness tracking.
 *
 * The key engineering decision here (see docs/ADR-002-status-state-machine.md):
 * status changes are NOT a free-for-all enum swap. They follow a defined
 * state machine (VALID_TRANSITIONS below) so you can't, say, jump straight
 * from DECOMMISSIONED back to FULLY_MISSION_CAPABLE without going through
 * a real workflow. This mirrors how readiness reporting actually has to
 * work operationally, and it's the kind of domain rule that separates a
 * real system from a CRUD demo.
 */
@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final MaintenanceEventRepository maintenanceEventRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    private static final Map<EquipmentStatus, Set<EquipmentStatus>> VALID_TRANSITIONS = new EnumMap<>(EquipmentStatus.class);
    static {
        VALID_TRANSITIONS.put(EquipmentStatus.FULLY_MISSION_CAPABLE,
                EnumSet.of(EquipmentStatus.PARTIALLY_MISSION_CAPABLE, EquipmentStatus.NOT_MISSION_CAPABLE, EquipmentStatus.SCHEDULED_MAINTENANCE));
        VALID_TRANSITIONS.put(EquipmentStatus.PARTIALLY_MISSION_CAPABLE,
                EnumSet.of(EquipmentStatus.FULLY_MISSION_CAPABLE, EquipmentStatus.NOT_MISSION_CAPABLE, EquipmentStatus.SCHEDULED_MAINTENANCE));
        VALID_TRANSITIONS.put(EquipmentStatus.NOT_MISSION_CAPABLE,
                EnumSet.of(EquipmentStatus.SCHEDULED_MAINTENANCE, EquipmentStatus.PARTIALLY_MISSION_CAPABLE, EquipmentStatus.DECOMMISSIONED));
        VALID_TRANSITIONS.put(EquipmentStatus.SCHEDULED_MAINTENANCE,
                EnumSet.of(EquipmentStatus.FULLY_MISSION_CAPABLE, EquipmentStatus.PARTIALLY_MISSION_CAPABLE, EquipmentStatus.NOT_MISSION_CAPABLE));
        VALID_TRANSITIONS.put(EquipmentStatus.DECOMMISSIONED, EnumSet.noneOf(EquipmentStatus.class));
    }

    @PreAuthorize("isAuthenticated()")
    public List<EquipmentResponse> findByUnit(Long unitId) {
        return equipmentRepository.findByUnitId(unitId).stream()
                .map(EquipmentResponse::from)
                .toList();
    }

    @PreAuthorize("hasAnyRole('MAINTAINER', 'ADMIN')")
    @Transactional
    public EquipmentResponse updateStatus(Long equipmentId, StatusUpdateRequest request, String actorUsername) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment " + equipmentId + " not found"));

        EquipmentStatus current = equipment.getStatus();
        EquipmentStatus target = request.newStatus();

        if (!VALID_TRANSITIONS.getOrDefault(current, Set.of()).contains(target)) {
            throw new InvalidStatusTransitionException(
                    "Cannot transition equipment from " + current + " to " + target);
        }

        User actor = userRepository.findByUsername(actorUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + actorUsername));

        MaintenanceEvent event = MaintenanceEvent.builder()
                .equipment(equipment)
                .performedBy(actor)
                .timestamp(Instant.now())
                .previousStatus(current)
                .newStatus(target)
                .notes(request.notes())
                .build();
        maintenanceEventRepository.save(event);

        equipment.setStatus(target);
        equipment.setLastStatusChange(Instant.now());
        equipmentRepository.save(equipment);

        auditService.record(
                actorUsername,
                "EQUIPMENT_STATUS_CHANGE",
                "Equipment",
                equipmentId.toString(),
                current + " -> " + target
        );

        return EquipmentResponse.from(equipment);
    }
}
