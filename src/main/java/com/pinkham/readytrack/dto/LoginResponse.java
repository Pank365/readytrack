package com.pinkham.readytrack.dto;

public record LoginResponse(
        String token,
        String username,
        String role
) {}
