package com.securevault.repository;

import com.securevault.model.entity.Student;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserEmail(String email);

    Optional<Student> findByStudentIdentifier(String studentIdentifier);
}
