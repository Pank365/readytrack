package com.pinkham.readytrack.config;

import com.pinkham.readytrack.model.*;
import com.pinkham.readytrack.repository.EquipmentRepository;
import com.pinkham.readytrack.repository.UnitRepository;
import com.pinkham.readytrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Seeds a handful of demo records on startup so the API is immediately
 * explorable (e.g. via the Swagger UI at /swagger-ui.html) without needing
 * to hand-write SQL first. Runs against whatever datasource is active -
 * safe for the default H2 in-memory profile; for the postgres profile you'd
 * gate this behind a "dev" Spring profile instead (see README roadmap).
 */
@Component
@RequiredArgsConstructor
public class DevDataSeeder implements CommandLineRunner {

    private final UnitRepository unitRepository;
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (unitRepository.count() > 0) {
            return; // already seeded
        }

        Unit alpha = unitRepository.save(Unit.builder()
                .name("Alpha Battery")
                .designation("2-43 ADA")
                .build());

        userRepository.save(User.builder()
                .username("admin")
                .passwordHash(passwordEncoder.encode("ChangeMe123!"))
                .role(Role.ADMIN)
                .unit(alpha)
                .enabled(true)
                .build());

        userRepository.save(User.builder()
                .username("maintainer1")
                .passwordHash(passwordEncoder.encode("ChangeMe123!"))
                .role(Role.MAINTAINER)
                .unit(alpha)
                .enabled(true)
                .build());

        userRepository.save(User.builder()
                .username("commander1")
                .passwordHash(passwordEncoder.encode("ChangeMe123!"))
                .role(Role.COMMANDER)
                .unit(alpha)
                .enabled(true)
                .build());

        equipmentRepository.save(Equipment.builder()
                .serialNumber("GEN-10K-0042")
                .nomenclature("Generator Set, 10kW")
                .unit(alpha)
                .status(EquipmentStatus.FULLY_MISSION_CAPABLE)
                .lastStatusChange(Instant.now())
                .build());

        equipmentRepository.save(Equipment.builder()
                .serialNumber("RDR-AN-0007")
                .nomenclature("Radar Set, AN/MPQ-65")
                .unit(alpha)
                .status(EquipmentStatus.PARTIALLY_MISSION_CAPABLE)
                .lastStatusChange(Instant.now())
                .build());

        System.out.println("[ReadyTrack] Seeded demo data. Login with admin / ChangeMe123!");
    }
}
