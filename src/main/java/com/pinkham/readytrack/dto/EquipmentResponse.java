package com.pinkham.readytrack.dto;

import com.pinkham.readytrack.model.Equipment;
import com.pinkham.readytrack.model.EquipmentStatus;

import java.time.Instant;

public record EquipmentResponse(
        Long id,
        String serialNumber,
        String nomenclature,
        String unitName,
        EquipmentStatus status,
        Instant lastStatusChange,
        Instant nextScheduledMaintenance
) {
    public static EquipmentResponse from(Equipment e) {
        return new EquipmentResponse(
                e.getId(),
                e.getSerialNumber(),
                e.getNomenclature(),
                e.getUnit().getName(),
                e.getStatus(),
                e.getLastStatusChange(),
                e.getNextScheduledMaintenance()
        );
    }
}
