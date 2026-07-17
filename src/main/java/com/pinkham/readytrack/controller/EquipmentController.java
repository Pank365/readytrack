package com.pinkham.readytrack.controller;

import com.pinkham.readytrack.dto.EquipmentResponse;
import com.pinkham.readytrack.dto.StatusUpdateRequest;
import com.pinkham.readytrack.service.EquipmentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping("/unit/{unitId}")
    public List<EquipmentResponse> getByUnit(@PathVariable Long unitId) {
        return equipmentService.findByUnit(unitId);
    }

    @PatchMapping("/{id}/status")
    public EquipmentResponse updateStatus(@PathVariable Long id,
                                           @Valid @RequestBody StatusUpdateRequest request,
                                           Authentication authentication) {
        return equipmentService.updateStatus(id, request, authentication.getName());
    }
}
