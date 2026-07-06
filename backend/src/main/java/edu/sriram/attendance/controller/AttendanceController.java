package edu.sriram.attendance.controller;

import edu.sriram.attendance.dto.Dtos.AttendanceDto;
import edu.sriram.attendance.dto.Dtos.MarkRequest;
import edu.sriram.attendance.dto.Dtos.StatusResponse;
import edu.sriram.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // Logged-in student marks their own attendance.
    @PostMapping("/mark")
    public AttendanceDto mark(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody MarkRequest req) {
        requireLogin(principal);
        return attendanceService.mark(principal.getUsername(), req.deviceId().trim());
    }

    // Has the logged-in student already marked?
    @GetMapping("/status")
    public StatusResponse status(@AuthenticationPrincipal UserDetails principal) {
        requireLogin(principal);
        return attendanceService.status(principal.getUsername());
    }

    // Admin-only: full attendance list. Restricted to ROLE_ADMIN in SecurityConfig.
    @GetMapping("/all")
    public List<AttendanceDto> all() {
        return attendanceService.listAll();
    }

    private void requireLogin(UserDetails principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }
    }
}
