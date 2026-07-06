package edu.sriram.attendance.repo;

import edu.sriram.attendance.model.Attendance;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    boolean existsByStudentId(Long studentId);

    boolean existsByDeviceId(String deviceId);

    List<Attendance> findAllByOrderByMarkedAtDesc();
}
