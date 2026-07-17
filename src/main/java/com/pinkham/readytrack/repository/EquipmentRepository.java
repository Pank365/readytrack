package com.pinkham.readytrack.repository;

import com.pinkham.readytrack.model.Equipment;
import com.pinkham.readytrack.model.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByUnitId(Long unitId);
    List<Equipment> findByStatus(EquipmentStatus status);
    List<Equipment> findByUnitIdAndStatus(Long unitId, EquipmentStatus status);
}
