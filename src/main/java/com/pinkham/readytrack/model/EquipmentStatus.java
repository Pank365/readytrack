package com.pinkham.readytrack.model;

/**
 * Readiness status of a piece of equipment, modeled after standard
 * operational readiness reporting categories (simplified for this system).
 */
public enum EquipmentStatus {
    FULLY_MISSION_CAPABLE,      // FMC - ready for operational use
    PARTIALLY_MISSION_CAPABLE,  // PMC - operable with limitations
    NOT_MISSION_CAPABLE,        // NMC - down, awaiting maintenance
    SCHEDULED_MAINTENANCE,      // in planned maintenance window
    DECOMMISSIONED              // removed from active inventory
}
