package com.pinkham.readytrack.repository;

import com.pinkham.readytrack.model.MaintenanceEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceEventRepository extends JpaRepository<MaintenanceEvent, Long> {
    List<MaintenanceEvent> findByEquipmentIdOrderByTimestampDesc(Long equipmentId);
}
