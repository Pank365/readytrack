package com.pinkham.readytrack.model;

/**
 * Access roles for RBAC.
 *
 * OPERATOR   - can view equipment/readiness for their unit, log usage
 * MAINTAINER - can update equipment status and log maintenance events
 * COMMANDER  - full read access + readiness reports across units, cannot edit records directly
 * ADMIN      - full read/write, manages users and units
 */
public enum Role {
    OPERATOR,
    MAINTAINER,
    COMMANDER,
    ADMIN
}
