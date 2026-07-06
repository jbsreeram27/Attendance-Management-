package edu.sriram.attendance.security;

import edu.sriram.attendance.model.Student;
import edu.sriram.attendance.repo.StudentRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final StudentRepository students;

    public AppUserDetailsService(StudentRepository students) {
        this.students = students;
    }

    @Override
    public UserDetails loadUserByUsername(String rollNo) throws UsernameNotFoundException {
        Student student = students.findByRollNoIgnoreCase(rollNo)
                .orElseThrow(() -> new UsernameNotFoundException("No account for roll number: " + rollNo));
        return new User(
                student.getRollNo(),
                student.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_" + student.getRole().name())));
    }
}
