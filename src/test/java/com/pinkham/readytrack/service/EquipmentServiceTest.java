package com.pinkham.readytrack.service;

import com.pinkham.readytrack.dto.StatusUpdateRequest;
import com.pinkham.readytrack.exception.InvalidStatusTransitionException;
import com.pinkham.readytrack.model.*;
import com.pinkham.readytrack.repository.EquipmentRepository;
import com.pinkham.readytrack.repository.MaintenanceEventRepository;
import com.pinkham.readytrack.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipmentServiceTest {

    @Mock private EquipmentRepository equipmentRepository;
    @Mock private MaintenanceEventRepository maintenanceEventRepository;
    @Mock private UserRepository userRepository;
    @Mock private AuditService auditService;

    private EquipmentService equipmentService;

    private Equipment equipment;
    private User actor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        equipmentService = new EquipmentService(
                equipmentRepository, maintenanceEventRepository, userRepository, auditService);

        Unit unit = Unit.builder().id(1L).name("Alpha Battery").build();

        equipment = Equipment.builder()
                .id(10L)
                .serialNumber("GEN-10K-0042")
                .nomenclature("Generator Set, 10kW")
                .unit(unit)
                .status(EquipmentStatus.FULLY_MISSION_CAPABLE)
                .lastStatusChange(Instant.now())
                .build();

        actor = User.builder().id(1L).username("maintainer1").role(Role.MAINTAINER).build();

        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(equipment));
        when(userRepository.findByUsername("maintainer1")).thenReturn(Optional.of(actor));
        when(equipmentRepository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void allowsValidTransition_fromFmcToScheduledMaintenance() {
        StatusUpdateRequest request = new StatusUpdateRequest(EquipmentStatus.SCHEDULED_MAINTENANCE, "Routine PM");

        var result = equipmentService.updateStatus(10L, request, "maintainer1");

        assertEquals(EquipmentStatus.SCHEDULED_MAINTENANCE, result.status());
        verify(maintenanceEventRepository).save(any());
        verify(auditService).record(eq("maintainer1"), eq("EQUIPMENT_STATUS_CHANGE"), eq("Equipment"), eq("10"), anyString());
    }

    @Test
    void rejectsInvalidTransition_fromDecommissionedToFmc() {
        equipment.setStatus(EquipmentStatus.DECOMMISSIONED);
        StatusUpdateRequest request = new StatusUpdateRequest(EquipmentStatus.FULLY_MISSION_CAPABLE, "Trying to un-decommission");

        assertThrows(InvalidStatusTransitionException.class,
                () -> equipmentService.updateStatus(10L, request, "maintainer1"));

        // Critically: no maintenance event or audit record should be written
        // for a rejected transition.
        verify(maintenanceEventRepository, never()).save(any());
        verify(auditService, never()).record(any(), any(), any(), any(), any());
    }

    @Test
    void rejectsDirectJump_fromNmcToFmc_mustGoThroughMaintenance() {
        equipment.setStatus(EquipmentStatus.NOT_MISSION_CAPABLE);
        StatusUpdateRequest request = new StatusUpdateRequest(EquipmentStatus.FULLY_MISSION_CAPABLE, "Skipping maintenance step");

        assertThrows(InvalidStatusTransitionException.class,
                () -> equipmentService.updateStatus(10L, request, "maintainer1"));
    }
}
