package edu.sriram.attendance.service;

import edu.sriram.attendance.dto.Dtos.AttendanceDto;
import edu.sriram.attendance.dto.Dtos.StatusResponse;
import edu.sriram.attendance.model.Attendance;
import edu.sriram.attendance.model.Student;
import edu.sriram.attendance.repo.AttendanceRepository;
import edu.sriram.attendance.repo.StudentRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AttendanceService {

    private final AttendanceRepository attendance;
    private final StudentRepository students;

    public AttendanceService(AttendanceRepository attendance, StudentRepository students) {
        this.attendance = attendance;
        this.students = students;
    }

    private Student requireStudent(String rollNo) {
        return students.findByRollNoIgnoreCase(rollNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found."));
    }

    public AttendanceDto mark(String rollNo, String deviceId) {
        Student student = requireStudent(rollNo);

        // Rule 1: a student may mark attendance only once.
        if (attendance.existsByStudentId(student.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You have already marked your attendance.");
        }
        // Rule 2: a device may enrol attendance only once.
        if (attendance.existsByDeviceId(deviceId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This device has already been used to mark attendance.");
        }

        Attendance saved = attendance.save(new Attendance(student, deviceId));
        return toDto(saved);
    }

    public StatusResponse status(String rollNo) {
        Student student = requireStudent(rollNo);
        return attendance.findAllByOrderByMarkedAtDesc().stream()
                .filter(a -> a.getStudent().getId().equals(student.getId()))
                .findFirst()
                .map(a -> new StatusResponse(true, a.getMarkedAt()))
                .orElse(new StatusResponse(false, null));
    }

    public List<AttendanceDto> listAll() {
        return attendance.findAllByOrderByMarkedAtDesc().stream()
                .map(this::toDto)
                .toList();
    }

    private AttendanceDto toDto(Attendance a) {
        Student s = a.getStudent();
        return new AttendanceDto(a.getId(), s.getName(), s.getRollNo(), s.getDepartment(), a.getMarkedAt());
    }
}
