package edu.sriram.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

/**
 * Request/response payloads, grouped as records in one file for brevity.
 */
public final class Dtos {

    private Dtos() {
    }

    public record RegisterRequest(
            @NotBlank String name,
            @NotBlank String rollNo,
            @NotBlank String department,
            @NotBlank String password) {
    }

    public record LoginRequest(
            @NotBlank String rollNo,
            @NotBlank String password) {
    }

    public record AuthResponse(
            String token,
            String name,
            String rollNo,
            String department,
            String role) {
    }

    public record MarkRequest(
            @NotBlank String deviceId) {
    }

    public record StatusResponse(
            boolean marked,
            Instant markedAt) {
    }

    public record AttendanceDto(
            Long id,
            String name,
            String rollNo,
            String department,
            Instant markedAt) {
    }

    public record MessageResponse(
            String message) {
    }
}
