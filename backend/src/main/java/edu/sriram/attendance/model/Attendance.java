package edu.sriram.attendance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "attendance")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One attendance row per student (enforced in the service layer).
    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    // The device this attendance was submitted from.
    @Column(nullable = false)
    private String deviceId;

    @Column(nullable = false)
    private Instant markedAt = Instant.now();

    public Attendance() {
    }

    public Attendance(Student student, String deviceId) {
        this.student = student;
        this.deviceId = deviceId;
        this.markedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public Instant getMarkedAt() {
        return markedAt;
    }
}
