package edu.sriram.attendance.config;

import edu.sriram.attendance.model.Role;
import edu.sriram.attendance.model.Student;
import edu.sriram.attendance.repo.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the admin account on first startup if it does not already exist.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final StudentRepository students;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.rollNo}")
    private String adminRollNo;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.name}")
    private String adminName;

    public DataSeeder(StudentRepository students, PasswordEncoder passwordEncoder) {
        this.students = students;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (students.existsByRollNoIgnoreCase(adminRollNo)) {
            return;
        }
        Student admin = new Student(
                adminName,
                adminRollNo,
                "Administration",
                passwordEncoder.encode(adminPassword),
                Role.ADMIN);
        students.save(admin);
        log.info("Seeded admin account (rollNo='{}'). Change the password in production.", adminRollNo);
    }
}
