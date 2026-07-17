package com.pinkham.readytrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ReadyTrack - Secure Equipment Readiness & Maintenance Tracking System.
 *
 * Models the equipment status / maintenance / readiness reporting workflow
 * used in military maintenance operations, rebuilt as a modern, secured
 * multi-tenant web application with full audit traceability.
 */
@SpringBootApplication
public class ReadyTrackApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReadyTrackApplication.class, args);
    }
}
