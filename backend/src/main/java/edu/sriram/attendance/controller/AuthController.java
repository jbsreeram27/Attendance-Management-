package edu.sriram.attendance.controller;

import edu.sriram.attendance.dto.Dtos.AuthResponse;
import edu.sriram.attendance.dto.Dtos.LoginRequest;
import edu.sriram.attendance.dto.Dtos.RegisterRequest;
import edu.sriram.attendance.model.Student;
import edu.sriram.attendance.repo.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final edu.sriram.attendance.service.AuthService authService;
    private final StudentRepository students;

    public AuthController(edu.sriram.attendance.service.AuthService authService, StudentRepository students) {
        this.authService = authService;
        this.students = students;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/me")
    public AuthResponse me(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in.");
        }
        Student student = students.findByRollNoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found."));
        return new AuthResponse(
                null,
                student.getName(),
                student.getRollNo(),
                student.getDepartment(),
                student.getRole().name());
    }
}
