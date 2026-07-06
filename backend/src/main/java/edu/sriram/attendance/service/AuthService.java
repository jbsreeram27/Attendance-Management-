package edu.sriram.attendance.service;

import edu.sriram.attendance.dto.Dtos.AuthResponse;
import edu.sriram.attendance.dto.Dtos.LoginRequest;
import edu.sriram.attendance.dto.Dtos.RegisterRequest;
import edu.sriram.attendance.model.Role;
import edu.sriram.attendance.model.Student;
import edu.sriram.attendance.repo.StudentRepository;
import edu.sriram.attendance.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final StudentRepository students;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            StudentRepository students,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.students = students;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest req) {
        String rollNo = req.rollNo().trim();
        if (students.existsByRollNoIgnoreCase(rollNo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An account with this roll number already exists. Please log in.");
        }
        Student student = new Student(
                req.name().trim(),
                rollNo,
                req.department().trim(),
                passwordEncoder.encode(req.password()),
                Role.STUDENT);
        students.save(student);
        return toAuthResponse(student);
    }

    public AuthResponse login(LoginRequest req) {
        String rollNo = req.rollNo().trim();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(rollNo, req.password()));
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid roll number or password.");
        }
        Student student = students.findByRollNoIgnoreCase(rollNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found."));
        return toAuthResponse(student);
    }

    private AuthResponse toAuthResponse(Student student) {
        String token = jwtService.generateToken(student.getRollNo(), student.getRole().name());
        return new AuthResponse(
                token,
                student.getName(),
                student.getRollNo(),
                student.getDepartment(),
                student.getRole().name());
    }
}
