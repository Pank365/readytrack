package com.pinkham.readytrack.dto;

import com.pinkham.readytrack.model.EquipmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest(
        @NotNull EquipmentStatus newStatus,
        @Size(max = 1000) String notes
) {}
